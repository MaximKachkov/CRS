package com.mycompany.crsproject.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class AcademicPerformanceReport implements Serializable {

    private static final long serialVersionUID = 1L;

    public static class CourseLine implements Serializable {
        private static final long serialVersionUID = 1L;

        private String courseCode;
        private String courseTitle;
        private int creditHours;
        private String grade;
        private double gradePoint;

        public CourseLine() {
            // default constructor kept for serialization
        }

        public CourseLine(String courseCode, String courseTitle, int creditHours, String grade, double gradePoint) {
            // simple data holder for one course line in the report
            this.courseCode = courseCode;
            this.courseTitle = courseTitle;
            this.creditHours = creditHours;
            this.grade = grade;
            this.gradePoint = gradePoint;
        }

        public String getCourseCode() { return courseCode; }
        public String getCourseTitle() { return courseTitle; }
        public int getCreditHours() { return creditHours; }
        public String getGrade() { return grade; }
        public double getGradePoint() { return gradePoint; }
    }

    private Student student;
    private int yearOfStudy;
    private int semester;
    private List<CourseLine> lines = new ArrayList<>();
    private double semesterGpa;
    private double cumulativeGpa;

    public AcademicPerformanceReport() {
        // default constructor kept for serialization
    }

    public AcademicPerformanceReport(Student student, int yearOfStudy, int semester) {
        // report scope = a specific student + year/semester
        this.student = student;
        this.yearOfStudy = yearOfStudy;
        this.semester = semester;
    }

    public Student getStudent() { return student; }
    public int getYearOfStudy() { return yearOfStudy; }
    public int getSemester() { return semester; }

    public List<CourseLine> getLines() { return lines; }
    public void setLines(List<CourseLine> lines) {
        // allow replacing the generated report lines
        this.lines = lines;
    }

    public double getSemesterGpa() { return semesterGpa; }
    public void setSemesterGpa(double semesterGpa) {
        // GPA for this semester only
        this.semesterGpa = semesterGpa;
    }

    public double getCumulativeGpa() { return cumulativeGpa; }
    public void setCumulativeGpa(double cumulativeGpa) {
        // GPA across all semesters up to now
        this.cumulativeGpa = cumulativeGpa;
    }
}
