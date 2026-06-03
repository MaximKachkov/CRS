package com.mycompany.crsproject.service;

import com.mycompany.crsproject.model.AuditAction;
import com.mycompany.crsproject.model.User;
import com.mycompany.crsproject.repository.UserRepository;
import com.mycompany.crsproject.util.PasswordUtil;

public class AuthService {

    private final UserRepository userRepository;
    private final LoginLogService loginLogService;
    private final AuditLogService auditLogService;

    public AuthService() {
        // default wiring for normal app usage
        this.userRepository = new UserRepository();
        this.loginLogService = new LoginLogService();
        this.auditLogService = new AuditLogService();
    }

    public AuthService(UserRepository userRepository, LoginLogService loginLogService) {
        // constructor for testing / manual wiring
        this.userRepository = userRepository;
        this.loginLogService = loginLogService;
        this.auditLogService = new AuditLogService();
    }

    public User login(String username, String plainPassword) {
        // basic input validation (fail fast)
        if (username == null || username.isBlank()) return null;
        if (plainPassword == null) return null;

        // look up user by username
        User u = userRepository.findByUsername(username);
        if (u == null) return null;
        if (!u.isActive()) return null;

        // verify password hash against input password
        boolean ok = PasswordUtil.verifyPassword(plainPassword, u.getPasswordHash());
        if (!ok) return null;

        // log login time + set session current user
        loginLogService.logLogin(u.getUsername());
        SessionContext.setCurrentUser(u);

        // write audit event for successful login
        auditLogService.log(u, AuditAction.LOGIN, u.getId(), "User logged in");

        return u;
    }

    public void logout(User user) {
        // logout should be safe to call even if user is null
        if (user == null) return;

        // close the latest open login session for this username
        loginLogService.logLogout(user.getUsername());
        auditLogService.log(user, AuditAction.LOGOUT, user.getId(), "User logged out");

        // clear current session
        SessionContext.clear();
    }
}
