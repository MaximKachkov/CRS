package com.mycompany.crsproject.model;

import com.mycompany.crsproject.util.ValidationUtil;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Student implements Serializable {

    private static final long serialVersionUID = 1L;

    private String studentId;
    private String name;
    private String program;
    private int year;
    private int semester;
    private boolean eligibleNextLevel;

    private List<GradeRecord> grades = new ArrayList<>();

    public Student() {
        // default constructor kept for serialization
    }

    public Student(String studentId, String name, String program, int year, int semester) {
        // validate key fields through setters
        setStudentId(studentId);
        setName(name);
        setProgram(program);
        setYear(year);
        setSemester(semester);
        // default = not eligible until rules check sets it
        this.eligibleNextLevel = false;
    }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) {
        // student id must be present to identify the student
        this.studentId = ValidationUtil.requireNonBlank(studentId, "Student ID");
    }

    public String getName() { return name; }
    public void setName(String name) {
        // enforce a real name for display
        this.name = ValidationUtil.requireNonBlank(name, "Student name");
    }

    public String getProgram() { return program; }
    public void setProgram(String program) {
        // program should not be empty
        this.program = ValidationUtil.requireNonBlank(program, "Program");
    }

    public int getYear() { return year; }
    public void setYear(int year) {
        // year must be at least 1
        this.year = ValidationUtil.requireMin(year, 1, "Year");
    }

    public int getSemester() { return semester; }
    public void setSemester(int semester) {
        // semester must be at least 1
        this.semester = ValidationUtil.requireMin(semester, 1, "Semester");
    }

    public boolean isEligibleNextLevel() { return eligibleNextLevel; }
    public void setEligibleNextLevel(boolean eligibleNextLevel) {
        // flag can be computed by service layer and stored here
        this.eligibleNextLevel = eligibleNextLevel;
    }

    public List<GradeRecord> getGrades() { return grades; }
    public void setGrades(List<GradeRecord> grades) {
        // keep list always non-null to avoid null checks everywhere
        this.grades = (grades == null) ? new ArrayList<>() : grades;
    }

    @Override
    public String toString() {
        // display format used across UI/debug printing
        return studentId + " - " + name;
    }
}
