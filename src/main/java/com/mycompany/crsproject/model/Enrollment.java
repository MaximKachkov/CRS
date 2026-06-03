package com.mycompany.crsproject.model;

import com.mycompany.crsproject.util.ValidationUtil;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Enrollment implements Serializable {

    private static final long serialVersionUID = 1L;

    private String enrollmentId;
    private String studentId;
    private int yearOfStudy;
    private int semester;
    private LocalDateTime registeredAt;

    public Enrollment() {
        // default constructor kept for serialization
    }

    public Enrollment(String enrollmentId, String studentId, int yearOfStudy, int semester, LocalDateTime registeredAt) {
        // validate core fields through setters
        setEnrollmentId(enrollmentId);
        setStudentId(studentId);
        setYearOfStudy(yearOfStudy);
        setSemester(semester);
        this.registeredAt = registeredAt;
    }

    public String getEnrollmentId() { return enrollmentId; }
    public void setEnrollmentId(String enrollmentId) {
        // enrollment id should never be blank
        this.enrollmentId = ValidationUtil.requireNonBlank(enrollmentId, "Enrollment ID");
    }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) {
        // student id must be present to link enrollment
        this.studentId = ValidationUtil.requireNonBlank(studentId, "Student ID");
    }

    public int getYearOfStudy() { return yearOfStudy; }
    public void setYearOfStudy(int yearOfStudy) {
        // year must be at least 1
        this.yearOfStudy = ValidationUtil.requireMin(yearOfStudy, 1, "Year of study");
    }

    public int getSemester() { return semester; }
    public void setSemester(int semester) {
        // semester must be at least 1
        this.semester = ValidationUtil.requireMin(semester, 1, "Semester");
    }

    public LocalDateTime getRegisteredAt() { return registeredAt; }
    public void setRegisteredAt(LocalDateTime registeredAt) {
        // registration timestamp can be set by service layer
        this.registeredAt = registeredAt;
    }

    @Override
    public String toString() {
        // readable enrollment summary for debug prints
        return enrollmentId + " student=" + studentId + " Y" + yearOfStudy + " S" + semester + " at " + registeredAt;
    }
}
