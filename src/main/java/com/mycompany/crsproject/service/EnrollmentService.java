package com.mycompany.crsproject.service;

import com.mycompany.crsproject.model.AuditAction;
import com.mycompany.crsproject.model.Enrollment;
import com.mycompany.crsproject.model.Student;
import com.mycompany.crsproject.repository.EnrollmentRepository;
import com.mycompany.crsproject.util.IdGeneratorUtil;

import java.time.LocalDateTime;

public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final AuthorizationService authorizationService;
    private final AuditLogService auditLogService;
    private final EligibilityService eligibilityService;

    public EnrollmentService() {
        // default wiring for normal app usage
        this.enrollmentRepository = new EnrollmentRepository();
        this.authorizationService = new AuthorizationService();
        this.auditLogService = new AuditLogService();
        this.eligibilityService = new EligibilityService();
    }

    public Enrollment registerIfEligible(Student student, int yearOfStudy, int semester) {
        // only roles allowed to check eligibility can register
        authorizationService.requireEligibilityAccess(SessionContext.getCurrentUser());

        if (student == null) throw new ServiceException("Student cannot be null");
        if (yearOfStudy < 1) throw new ServiceException("Year of study must be at least 1");
        if (semester < 1) throw new ServiceException("Semester must be at least 1");

        // refresh eligibility flag before making decision
        eligibilityService.updateEligibilityFlag(student);

        if (!student.isEligibleNextLevel()) {
            throw new ServiceException("Student is not eligible to register for next level");
        }

        // prevent duplicates for same student + term
        Enrollment existing = enrollmentRepository.findByStudentAndTerm(student.getStudentId(), yearOfStudy, semester);
        if (existing != null) return existing;

        Enrollment enrollment = new Enrollment(
                IdGeneratorUtil.nextEnrollmentId(),
                student.getStudentId(),
                yearOfStudy,
                semester,
                LocalDateTime.now()
        );
        enrollmentRepository.add(enrollment);

        // store audit entry for traceability
        auditLogService.log(
                SessionContext.getCurrentUser(),
                AuditAction.ENROLLMENT_REGISTER,
                enrollment.getEnrollmentId(),
                "Registered studentId=" + student.getStudentId() + " Y" + yearOfStudy + " S" + semester
        );

        return enrollment;
    }
}
