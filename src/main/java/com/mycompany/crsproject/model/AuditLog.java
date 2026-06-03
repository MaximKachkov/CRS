package com.mycompany.crsproject.model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class AuditLog implements Serializable {

    private static final long serialVersionUID = 1L;

    private String id;
    private LocalDateTime timestamp;
    private String actorUserId;
    private String actorUsername;
    private String actorRole;

    private AuditAction action;
    private String targetId;
    private String details;

    public AuditLog() {
        // default constructor kept for serialization
    }

    public AuditLog(String id,
                    LocalDateTime timestamp,
                    String actorUserId,
                    String actorUsername,
                    String actorRole,
                    AuditAction action,
                    String targetId,
                    String details) {
        // store a full audit event snapshot
        this.id = id;
        this.timestamp = timestamp;
        this.actorUserId = actorUserId;
        this.actorUsername = actorUsername;
        this.actorRole = actorRole;
        this.action = action;
        this.targetId = targetId;
        this.details = details;
    }

    public String getId() { return id; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public String getActorUserId() { return actorUserId; }
    public String getActorUsername() { return actorUsername; }
    public String getActorRole() { return actorRole; }
    public AuditAction getAction() { return action; }
    public String getTargetId() { return targetId; }
    public String getDetails() { return details; }

    @Override
    public String toString() {
        // build a compact readable log line for console/debug prints
        return timestamp + " " + action
                + " actor=" + actorUsername + "(" + actorRole + ")"
                + (targetId == null || targetId.isBlank() ? "" : " target=" + targetId)
                + (details == null || details.isBlank() ? "" : " details=" + details);
    }
}
