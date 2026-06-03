package com.mycompany.crsproject.model;

import com.mycompany.crsproject.util.ValidationUtil;

import java.io.Serializable;

public class CourseComponent implements Serializable {

    private static final long serialVersionUID = 1L;

    private String componentName;
    private double weightage;

    public CourseComponent() {
        // default constructor kept for serialization
    }

    public CourseComponent(String componentName, double weightage) {
        // validate fields through setters to enforce rules
        setComponentName(componentName);
        setWeightage(weightage);
    }

    public String getComponentName() {
        return componentName;
    }

    public void setComponentName(String componentName) {
        // prevent empty component names in stored data
        this.componentName = ValidationUtil.requireNonBlank(componentName, "Component name");
    }

    public double getWeightage() {
        return weightage;
    }

    public void setWeightage(double weightage) {
        // keep weightage in 0..1 range for GPA calculations
        this.weightage = ValidationUtil.requireRange(weightage, 0.0, 1.0, "Weightage");
    }

    @Override
    public String toString() {
        // show something readable like "Exam (60.0%)"
        return componentName + " (" + weightage * 100 + "%)";
    }
}
