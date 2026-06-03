package com.mycompany.crsproject.model;

import com.mycompany.crsproject.util.ValidationUtil;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Course implements Serializable {

    private static final long serialVersionUID = 1L;

    private String courseCode;
    private String courseTitle;
    private int creditHours;

    private List<CourseComponent> components = new ArrayList<>();

    public Course() {
        // default constructor kept for serialization
    }

    public Course(String courseCode, String courseTitle, int creditHours) {
        // use setters so validation rules are applied
        setCourseCode(courseCode);
        setCourseTitle(courseTitle);
        setCreditHours(creditHours);
    }

    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) {
        // enforce non-empty course code (like CSC101)
        this.courseCode = ValidationUtil.requireNonBlank(courseCode, "Course code");
    }

    public String getCourseTitle() { return courseTitle; }
    public void setCourseTitle(String courseTitle) {
        // enforce non-empty title for UI readability
        this.courseTitle = ValidationUtil.requireNonBlank(courseTitle, "Course title");
    }

    public int getCreditHours() { return creditHours; }
    public void setCreditHours(int creditHours) {
        // credit hours must be at least 1
        this.creditHours = ValidationUtil.requireMin(creditHours, 1, "Credit hours");
    }

    public List<CourseComponent> getComponents() { return components; }
    public void setComponents(List<CourseComponent> components) {
        // prevent null list to avoid null checks everywhere
        this.components = (components == null) ? new ArrayList<>() : components;
    }

    @Override
    public String toString() {
        // display format used across UI/debug printing
        return courseCode + " - " + courseTitle;
    }
}
