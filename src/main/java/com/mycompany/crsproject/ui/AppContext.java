package com.mycompany.crsproject.ui;

import com.mycompany.crsproject.model.User;
import com.mycompany.crsproject.service.*;

public class AppContext {

    private final AuthService authService = new AuthService();
    private final UserService userService = new UserService();
    private final StudentService studentService = new StudentService();
    private final CourseService courseService = new CourseService();
    private final EnrollmentService enrollmentService = new EnrollmentService();
    private final RecoveryPlanService recoveryPlanService = new RecoveryPlanService();
    private final ReportService reportService = new ReportService();
    private final AuditLogService auditLogService = new AuditLogService();
    private final LoginLogService loginLogService = new LoginLogService();

    public AuthService auth() { return authService; }
    public UserService users() { return userService; }
    public StudentService students() { return studentService; }
    public CourseService courses() { return courseService; }
    public EnrollmentService enrollment() { return enrollmentService; }
    public RecoveryPlanService recovery() { return recoveryPlanService; }
    public ReportService reports() { return reportService; }
    public AuditLogService auditLogs() { return auditLogService; }
    public LoginLogService loginLogs() { return loginLogService; }

    public User currentUser() {
        return SessionContext.getCurrentUser(); // convenience accessor for UI classes
    }

    public String currentRole() {
        User u = currentUser();
        return u == null ? "" : u.getRoleCode(); // role code is used for permission checks + logging
    }

    public void logout() {
        User u = currentUser();
        authService.logout(u); // delegate logout to AuthService (and let it handle logging)
    }
}
