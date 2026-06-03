package com.mycompany.crsproject.model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class EmailNotificationLog implements Serializable {

    private static final long serialVersionUID = 1L;

    private String id;
    private String to;
    private String subject;
    private LocalDateTime sentAt;
    private boolean success;
    private String errorMessage;

    public EmailNotificationLog() {
        // default constructor kept for serialization
    }

    public EmailNotificationLog(String id, String to, String subject, LocalDateTime sentAt, boolean success, String errorMessage) {
        // store one email sending attempt (success or failure)
        this.id = id;
        this.to = to;
        this.subject = subject;
        this.sentAt = sentAt;
        this.success = success;
        this.errorMessage = errorMessage;
    }

    public String getId() {
        return id;
    }

    public String getTo() {
        return to;
    }

    public String getSubject() {
        return subject;
    }

    public LocalDateTime getSentAt() {
        return sentAt;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setTo(String to) {
        this.to = to;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public void setSentAt(LocalDateTime sentAt) {
        this.sentAt = sentAt;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    @Override
    public String toString() {
        // compact print for debugging and admin logs
        return "EmailNotificationLog{id='" + id + "', to='" + to + "', subject='" + subject +
                "', sentAt=" + sentAt + ", success=" + success +
                (errorMessage == null || errorMessage.isBlank() ? "" : ", error='" + errorMessage + "'") + "}";
    }
}
