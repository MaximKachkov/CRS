package com.mycompany.crsproject.service;

import com.mycompany.crsproject.model.User;

import java.util.Set;

public class AuthorizationService {

    public static final String SYSTEM_ADMIN = "SYSTEM_ADMIN";
    public static final String COURSE_ADMIN = "COURSE_ADMIN";
    public static final String INSTRUCTOR = "INSTRUCTOR";
    public static final String ACADEMIC_OFFICER = "ACADEMIC_OFFICER";

    private static final Set<String> ALL_STAFF = Set.of(
            SYSTEM_ADMIN, COURSE_ADMIN, INSTRUCTOR, ACADEMIC_OFFICER
    );

    public void requireLoggedIn(User user) {
        // basic guard used by all other authorization checks
        if (user == null) throw new ServiceException("Access denied: please login first");
        if (!user.isActive()) throw new ServiceException("Access denied: account is deactivated");
    }

    public void requireUserManagement(User user) {
        // user management is restricted to System Admin only
        requireLoggedIn(user);
        if (!SYSTEM_ADMIN.equals(user.getRoleCode())) {
            throw new ServiceException("Only System Admin can manage users");
        }
    }

    public void requireLogsAccess(User user) {
        // logs are sensitive, System Admin only
        requireLoggedIn(user);
        if (!SYSTEM_ADMIN.equals(user.getRoleCode())) {
            throw new ServiceException("Only System Admin can view logs");
        }
    }

    public void requireCourseView(User user) {
        // staff roles can view courses
        requireLoggedIn(user);
        if (!ALL_STAFF.contains(user.getRoleCode())) {
            throw new ServiceException("Role not permitted to view courses");
        }
    }

    public void requireCourseManagement(User user) {
        // only Course Admin can edit/manage courses
        requireLoggedIn(user);
        if (!COURSE_ADMIN.equals(user.getRoleCode())) {
            throw new ServiceException("Only Course Admin can manage courses");
        }
    }

    public void requireStudentView(User user) {
        // staff roles can view students
        requireLoggedIn(user);
        if (!ALL_STAFF.contains(user.getRoleCode())) {
            throw new ServiceException("Role not permitted to view students");
        }
    }

    public void requireStudentManagement(User user) {
        // student management is Course Admin + Academic Officer
        requireLoggedIn(user);
        String role = user.getRoleCode();
        if (!COURSE_ADMIN.equals(role) && !ACADEMIC_OFFICER.equals(role)) {
            throw new ServiceException("Only Course Admin or Academic Officer can manage students");
        }
    }

    public boolean canStudentManagement(User user) {
        // quick boolean check (used by UI to enable/disable options)
        if (user == null) return false;
        if (!user.isActive()) return false;

        String role = user.getRoleCode();
        return COURSE_ADMIN.equals(role) || ACADEMIC_OFFICER.equals(role);
    }

    public void requireEligibilityAccess(User user) {
        // eligibility checking is limited to Course Admin + Academic Officer
        requireLoggedIn(user);
        String role = user.getRoleCode();
        if (!COURSE_ADMIN.equals(role) && !ACADEMIC_OFFICER.equals(role)) {
            throw new ServiceException("Role not permitted for eligibility checking");
        }
    }

    public void requireReportAccess(User user) {
        // report access is allowed for specific staff roles
        requireLoggedIn(user);
        String role = user.getRoleCode();
        if (!SYSTEM_ADMIN.equals(role)
                && !COURSE_ADMIN.equals(role)
                && !ACADEMIC_OFFICER.equals(role)) {
            throw new ServiceException("Role not permitted for reports");
        }
    }

    public void requireRecoveryPlanView(User user) {
        // staff roles can view recovery plans
        requireLoggedIn(user);
        if (!ALL_STAFF.contains(user.getRoleCode())) {
            throw new ServiceException("Role not permitted to view recovery plans");
        }
    }

    public void requireRecoveryPlanManage(User user) {
        // recovery plan creation/updates are Course Admin + Instructor
        requireLoggedIn(user);
        String role = user.getRoleCode();
        if (!COURSE_ADMIN.equals(role) && !INSTRUCTOR.equals(role)) {
            throw new ServiceException("Only Course Admin or Instructor can manage recovery plans");
        }
    }

    public void requireOutcomeRecord(User user) {
        // only Instructor can record final recovery outcome
        requireLoggedIn(user);
        if (!INSTRUCTOR.equals(user.getRoleCode())) {
            throw new ServiceException("Only Instructor can record recovery outcomes");
        }
    }
}
