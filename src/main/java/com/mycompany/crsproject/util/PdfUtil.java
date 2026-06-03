package com.mycompany.crsproject.util;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.mycompany.crsproject.model.AcademicPerformanceReport;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class PdfUtil {

    private PdfUtil() {
    }

    public static Path exportAcademicReportToPdf(AcademicPerformanceReport report, Path outputDir) {
        if (report == null) throw new IllegalArgumentException("Report cannot be null");
        if (outputDir == null) throw new IllegalArgumentException("Output directory cannot be null");

        try {
            if (!Files.exists(outputDir)) {
                Files.createDirectories(outputDir); // create output folder if missing
            }

            String safeStudentId = report.getStudent().getStudentId().replaceAll("[^a-zA-Z0-9]", ""); // safe for filenames
            String fileName = "AcademicReport_" + safeStudentId
                    + "_Y" + report.getYearOfStudy()
                    + "_S" + report.getSemester()
                    + ".pdf";

            Path out = outputDir.resolve(fileName);

            try (PdfWriter writer = new PdfWriter(out.toString());
                 PdfDocument pdf = new PdfDocument(writer);
                 Document doc = new Document(pdf)) {

                // header info section
                doc.add(new Paragraph("Academic Performance Report"));
                doc.add(new Paragraph("Student Name: " + report.getStudent().getName()));
                doc.add(new Paragraph("Student ID: " + report.getStudent().getStudentId()));
                doc.add(new Paragraph("Program: " + report.getStudent().getProgram()));
                doc.add(new Paragraph("Year of Study: " + report.getYearOfStudy()));
                doc.add(new Paragraph("Semester: " + report.getSemester()));
                doc.add(new Paragraph(" "));

                // table for course lines
                Table table = new Table(5);
                table.addHeaderCell("Course Code");
                table.addHeaderCell("Course Title");
                table.addHeaderCell("Credit Hours");
                table.addHeaderCell("Grade");
                table.addHeaderCell("Grade Point (4.0 Scale)");

                for (AcademicPerformanceReport.CourseLine line : report.getLines()) {
                    table.addCell(line.getCourseCode());
                    table.addCell(line.getCourseTitle());
                    table.addCell(String.valueOf(line.getCreditHours()));
                    table.addCell(line.getGrade());
                    table.addCell(String.valueOf(line.getGradePoint()));
                }

                doc.add(table);
                doc.add(new Paragraph(" "));
                doc.add(new Paragraph("Semester GPA: " + String.format("%.2f", report.getSemesterGpa())));
                doc.add(new Paragraph("Cumulative GPA (CGPA): " + String.format("%.2f", report.getCumulativeGpa())));
            }

            return out; // return path for logging/UI display

        } catch (IOException e) {
            throw new RuntimeException("Failed to export PDF", e);
        }
    }
}
