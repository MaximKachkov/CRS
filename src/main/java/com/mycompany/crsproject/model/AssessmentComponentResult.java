package com.mycompany.crsproject.model;

import com.mycompany.crsproject.util.ValidationUtil;

import java.io.Serializable;

public class AssessmentComponentResult implements Serializable {

    private static final long serialVersionUID = 1L;

    private String componentName;
    private double weightage;
    private boolean passed;

    public AssessmentComponentResult() {
        // default constructor kept for serialization
    }

    public AssessmentComponentResult(String componentName, double weightage, boolean passed) {
        // validate fields through setters to enforce rules
        setComponentName(componentName);
        setWeightage(weightage);
        this.passed = passed;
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
        // enforce 0..1 range so calculations stay correct
        this.weightage = ValidationUtil.requireRange(weightage, 0.0, 1.0, "Weightage");
    }

    public boolean isPassed() {
        return passed;
    }

    public void setPassed(boolean passed) {
        // simple flag used for pass/fail checks per component
        this.passed = passed;
    }
}
