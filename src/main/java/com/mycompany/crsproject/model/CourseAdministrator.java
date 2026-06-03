package com.mycompany.crsproject.model;

public class CourseAdministrator extends User {

    private static final long serialVersionUID = 1L;

    public CourseAdministrator() {
        super(); // keep default constructor for serialization/framework usage
    }

    public CourseAdministrator(String id,
                               String username,
                               String passwordHash,
                               String fullName,
                               String email,
                               boolean active) {
        // pass common user fields to the base class
        super(id, username, passwordHash, fullName, email, active);
    }

    @Override
    public String getRoleDisplayName() {
        // UI-friendly role name
        return "Course Administrator";
    }

    @Override
    public String getRoleCode() {
        // system/internal role code used for checks and audit logs
        return "COURSE_ADMIN";
    }
}
