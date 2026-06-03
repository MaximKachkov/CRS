package com.mycompany.crsproject.service;

import com.mycompany.crsproject.model.LoginLog;
import com.mycompany.crsproject.repository.LoginLogRepository;

import java.util.List;

public class LoginLogService {

    private final LoginLogRepository loginLogRepository;
    private final AuthorizationService authorizationService;

    public LoginLogService() {
        // default wiring for normal app usage
        this.loginLogRepository = new LoginLogRepository();
        this.authorizationService = new AuthorizationService();
    }

    public LoginLogService(LoginLogRepository loginLogRepository) {
        // constructor for testing / manual wiring
        this.loginLogRepository = loginLogRepository;
        this.authorizationService = new AuthorizationService();
    }

    public void logLogin(String username) {
        // username must exist because it becomes the log key
        if (username == null || username.isBlank()) throw new ServiceException("Username is required for login log");
        long now = System.currentTimeMillis();

        // create a new log entry for this login moment
        LoginLog log = new LoginLog(username.trim(), now);
        loginLogRepository.add(log);
    }

    public void logLogout(String username) {
        // logout must match the latest "open" login record
        if (username == null || username.isBlank()) throw new ServiceException("Username is required for logout log");

        String u = username.trim();
        long now = System.currentTimeMillis();

        // search backwards to find the latest session without logout time
        List<LoginLog> logs = loginLogRepository.findAll();
        for (int i = logs.size() - 1; i >= 0; i--) {
            LoginLog l = logs.get(i);
            if (l == null) continue;

            if (u.equalsIgnoreCase(l.getUsername()) && !l.hasLogout()) {
                l.setLogoutEpochMillis(now);
                loginLogRepository.saveAll(logs); // persist updated logs list
                return;
            }
        }
    }

    public List<LoginLog> getAllLogs() {
        // logs are admin-only
        authorizationService.requireLogsAccess(SessionContext.getCurrentUser());
        return loginLogRepository.findAll();
    }
}
