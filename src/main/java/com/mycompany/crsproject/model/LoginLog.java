package com.mycompany.crsproject.model;

import java.io.Serializable;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

public class LoginLog implements Serializable {

    private static final long serialVersionUID = 1L;

    private String username;

    private long loginEpochMillis;
    private String loginTimeBinary;

    private Long logoutEpochMillis;
    private String logoutTimeBinary;

    public LoginLog() {
        // default constructor kept for serialization
    }

    public LoginLog(String username, long loginEpochMillis) {
        this.username = username;
        // use setter so binary string also gets generated
        setLoginEpochMillis(loginEpochMillis);
    }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public long getLoginEpochMillis() { return loginEpochMillis; }
    public String getLoginTimeBinary() { return loginTimeBinary; }

    public Long getLogoutEpochMillis() { return logoutEpochMillis; }
    public String getLogoutTimeBinary() { return logoutTimeBinary; }

    public void setLoginEpochMillis(long loginEpochMillis) {
        // keep both raw epoch time and binary representation (as required by your spec)
        this.loginEpochMillis = loginEpochMillis;
        this.loginTimeBinary = Long.toBinaryString(loginEpochMillis);
    }

    public void setLogoutEpochMillis(Long logoutEpochMillis) {
        // store logout time and compute binary string only when logout exists
        this.logoutEpochMillis = logoutEpochMillis;
        this.logoutTimeBinary = (logoutEpochMillis == null) ? null : Long.toBinaryString(logoutEpochMillis);
    }

    public boolean hasLogout() {
        // quick helper for UI/debug checks
        return logoutEpochMillis != null;
    }

    public LocalDateTime getLoginTime() {
        // convert epoch to local date-time for readable output
        return LocalDateTime.ofInstant(Instant.ofEpochMilli(loginEpochMillis), ZoneId.systemDefault());
    }

    public LocalDateTime getLogoutTime() {
        // convert epoch to local date-time only if logout exists
        if (logoutEpochMillis == null) return null;
        return LocalDateTime.ofInstant(Instant.ofEpochMilli(logoutEpochMillis), ZoneId.systemDefault());
    }

    @Override
    public String toString() {
        // include both epoch values and binary strings for verification/debugging
        return "LoginLog{username='" + username
                + "', loginEpochMillis=" + loginEpochMillis
                + ", loginBinary=" + loginTimeBinary
                + ", logoutEpochMillis=" + logoutEpochMillis
                + ", logoutBinary=" + logoutTimeBinary
                + "}";
    }
}
