package com.mycompany.crsproject.service;

import com.mycompany.crsproject.model.AuditAction;
import com.mycompany.crsproject.model.AuditLog;
import com.mycompany.crsproject.model.User;
import com.mycompany.crsproject.repository.AuditLogRepository;
import com.mycompany.crsproject.util.IdGeneratorUtil;

import java.time.LocalDateTime;
import java.util.List;

public class AuditLogService {

    private final AuditLogRepository auditLogRepository;
    private final AuthorizationService authorizationService;

    public AuditLogService() {
        // default wiring for normal app usage
        this.auditLogRepository = new AuditLogRepository();
        this.authorizationService = new AuthorizationService();
    }

    public void log(User actor, AuditAction action, String targetId, String details) {
        // action is required because it categorizes the audit event
        if (action == null) {
            throw new ServiceException("Audit action cannot be null");
        }

        // generate a unique id for the audit record
        String id = IdGeneratorUtil.newId("AUD");
        LocalDateTime now = LocalDateTime.now();

        // actor info is optional (system tasks may log with null actor)
        String actorId = actor == null ? "" : safe(actor.getId());
        String actorUsername = actor == null ? "" : safe(actor.getUsername());
        String actorRole = actor == null ? "" : safe(actor.getRoleCode());

        // normalize target/details so logs stay consistent
        String tid = targetId == null ? "" : targetId.trim();
        String det = details == null ? "" : details.trim();

        AuditLog log = new AuditLog(
                id, now,
                actorId, actorUsername, actorRole,
                action, tid, det
        );

        // persist the audit record immediately
        auditLogRepository.add(log);
    }

    public List<AuditLog> getAllLogs() {
        // only System Admin is allowed to view logs
        authorizationService.requireLogsAccess(SessionContext.getCurrentUser());
        return auditLogRepository.findAll();
    }

    private String safe(String v) {
        // small helper to avoid NPE + keep values trimmed
        return v == null ? "" : v.trim();
    }
}
