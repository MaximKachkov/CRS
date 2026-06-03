package com.mycompany.crsproject.service;

import com.mycompany.crsproject.model.AcademicPerformanceReport;
import com.mycompany.crsproject.model.AuditAction;
import com.mycompany.crsproject.model.GradeRecord;
import com.mycompany.crsproject.model.ReportExportLog;
import com.mycompany.crsproject.model.Student;
import com.mycompany.crsproject.repository.ReportExportLogRepository;
import com.mycompany.crsproject.util.IdGeneratorUtil;
import com.mycompany.crsproject.util.PdfUtil;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ReportService {

    private final EligibilityService eligibilityService;
    private final ReportExportLogRepository reportLogRepository;
    private final EmailNotificationService emailNotificationService;
    private final AuthorizationService authorizationService;
    private final AuditLogService auditLogService;

    public ReportService() {
        // default wiring for normal app usage
        this.eligibilityService = new EligibilityService();
        this.reportLogRepository = new ReportExportLogRepository();
        this.emailNotificationService = new EmailNotificationService();
        this.authorizationService = new AuthorizationService();
        this.auditLogService = new AuditLogService();
    }

    public AcademicPerformanceReport generateReport(Student student, int yearOfStudy, int semester) {
        // only allowed staff can generate reports
        authorizationService.requireReportAccess(SessionContext.getCurrentUser());

        if (student == null) throw new ServiceException("Student cannot be null");
        if (yearOfStudy <= 0) throw new ServiceException("Year of study must be positive");
        if (semester <= 0) throw new ServiceException("Semester must be positive");

        // create report object for that student + term
        AcademicPerformanceReport report = new AcademicPerformanceReport(student, yearOfStudy, semester);

        List<AcademicPerformanceReport.CourseLine> lines = new ArrayList<>();
        double semGpTimesCredits = 0.0;
        int semCredits = 0;

        // build lines only from matching year + semester grade records
        if (student.getGrades() != null) {
            for (GradeRecord gr : student.getGrades()) {
                if (gr == null || gr.getCourse() == null) continue;
                if (gr.getYearOfStudy() != yearOfStudy) continue;
                if (gr.getSemester() != semester) continue;

                int creditHours = gr.getCourse().getCreditHours();

                lines.add(new AcademicPerformanceReport.CourseLine(
                        gr.getCourse().getCourseCode(),
                        gr.getCourse().getCourseTitle(),
                        creditHours,
                        gr.getGradeLetter(),
                        gr.getGradePoint()
                ));

                // accumulate semester GPA using weighted credit hours
                semGpTimesCredits += gr.getGradePoint() * creditHours;
                semCredits += creditHours;
            }
        }

        // compute semester GPA and overall CGPA
        double semesterGpa = semCredits == 0 ? 0.0 : semGpTimesCredits / semCredits;
        double cgpa = eligibilityService.calculateCGPA(student);

        report.setLines(lines);
        report.setSemesterGpa(semesterGpa);
        report.setCumulativeGpa(cgpa);

        return report;
    }

    public Path exportToPdfAndLog(AcademicPerformanceReport report) {
        // only allowed staff can export reports
        authorizationService.requireReportAccess(SessionContext.getCurrentUser());

        if (report == null) throw new ServiceException("Report cannot be null");
        if (report.getStudent() == null) throw new ServiceException("Report has no student");

        // create PDF file in "reports" folder
        Path pdfPath = PdfUtil.exportAcademicReportToPdf(report, Path.of("reports"));

        // store export history record
        ReportExportLog log = new ReportExportLog(
                IdGeneratorUtil.newId("RPT"),
                report.getStudent().getStudentId(),
                report.getYearOfStudy(),
                report.getSemester(),
                pdfPath.toAbsolutePath().toString(),
                LocalDateTime.now()
        );
        reportLogRepository.add(log);

        // write audit entry for PDF export action
        auditLogService.log(
                SessionContext.getCurrentUser(),
                AuditAction.REPORT_EXPORT_PDF,
                log.getId(),
                "Exported PDF studentId=" + report.getStudent().getStudentId()
                        + " Y" + report.getYearOfStudy()
                        + " S" + report.getSemester()
                        + " path=" + pdfPath.toAbsolutePath()
        );

        return pdfPath;
    }

    public Path exportToPdfAndEmail(Student student, int yearOfStudy, int semester, String recipientEmail) {
        // only allowed staff can do report operations
        authorizationService.requireReportAccess(SessionContext.getCurrentUser());

        // generate and export report first
        AcademicPerformanceReport report = generateReport(student, yearOfStudy, semester);
        Path pdfPath = exportToPdfAndLog(report);

        // email is optional (only send when provided)
        if (recipientEmail != null && !recipientEmail.isBlank()) {
            emailNotificationService.sendAndLog(
                    recipientEmail,
                    "Academic Performance Report: " + student.getStudentId(),
                    "Your academic performance report was generated.\nSaved at: " + pdfPath.toAbsolutePath()
            );
        }

        return pdfPath;
    }
}
