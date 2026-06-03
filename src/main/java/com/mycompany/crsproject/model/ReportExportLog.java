package com.mycompany.crsproject.model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class ReportExportLog implements Serializable {

    private static final long serialVersionUID = 1L;

    private String id;
    private String studentId;
    private int yearOfStudy;
    private int semester;
    private String pdfPath;
    private LocalDateTime createdAt;

    public ReportExportLog() {
        // default constructor kept for serialization
    }

    public ReportExportLog(String id, String studentId, int yearOfStudy, int semester, String pdfPath, LocalDateTime createdAt) {
        // store one export event for auditing/history
        this.id = id;
        this.studentId = studentId;
        this.yearOfStudy = yearOfStudy;
        this.semester = semester;
        this.pdfPath = pdfPath;
        this.createdAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public String getStudentId() {
        return studentId;
    }

    public int getYearOfStudy() {
        return yearOfStudy;
    }

    public int getSemester() {
        return semester;
    }

    public String getPdfPath() {
        return pdfPath;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public void setYearOfStudy(int yearOfStudy) {
        this.yearOfStudy = yearOfStudy;
    }

    public void setSemester(int semester) {
        this.semester = semester;
    }

    public void setPdfPath(String pdfPath) {
        this.pdfPath = pdfPath;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        // readable export record for debugging/admin view
        return "ReportExportLog{id='" + id + "', studentId='" + studentId + "', year=" + yearOfStudy +
                ", semester=" + semester + ", pdfPath='" + pdfPath + "', createdAt=" + createdAt + "}";
    }
}
