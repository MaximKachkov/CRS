package com.mycompany.crsproject.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class GradeRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    private Course course;
    private GradeScale grade;
    private boolean passed;
    private int yearOfStudy;
    private int semester;

    private List<AssessmentComponentResult> componentResults = new ArrayList<>();

    public GradeRecord() {
        // default constructor kept for serialization
    }

    public GradeRecord(Course course, GradeScale grade, int yearOfStudy, int semester) {
        this.course = course;
        this.grade = grade;
        this.yearOfStudy = yearOfStudy;
        this.semester = semester;
        // pass/fail is derived automatically from grade points
        this.passed = grade != null && grade.getPoint() >= 2.0;
    }

    public Course getCourse() { return course; }
    public void setCourse(Course course) { this.course = course; }

    public GradeScale getGrade() { return grade; }

    public void setGrade(GradeScale grade) {
        this.grade = grade;
        // keep passed flag consistent when grade changes
        this.passed = grade != null && grade.getPoint() >= 2.0;
    }

    public String getGradeLetter() {
        // used for display/export purposes
        if (grade == null) return "";
        return grade.toDisplayString();
    }

    public double getGradePoint() {
        // grade point used for GPA calculations
        return grade == null ? 0.0 : grade.getPoint();
    }

    public boolean isPassed() { return passed; }

    public int getYearOfStudy() { return yearOfStudy; }
    public void setYearOfStudy(int yearOfStudy) { this.yearOfStudy = yearOfStudy; }

    public int getSemester() { return semester; }
    public void setSemester(int semester) { this.semester = semester; }

    public List<AssessmentComponentResult> getComponentResults() { return componentResults; }

    public void setComponentResults(List<AssessmentComponentResult> componentResults) {
        // prevent null list to avoid null checks everywhere
        this.componentResults = (componentResults == null) ? new ArrayList<>() : componentResults;
    }
}
