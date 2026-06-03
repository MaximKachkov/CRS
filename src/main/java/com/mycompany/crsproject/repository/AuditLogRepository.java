package com.mycompany.crsproject.repository;

import com.mycompany.crsproject.model.AuditLog;
import com.mycompany.crsproject.util.FileStorageUtil;

import java.util.List;

public class AuditLogRepository implements Repository<AuditLog> {

    private static final String FILE = "audit_logs.dat";

    @Override
    public List<AuditLog> findAll() {
        // read all audit logs from storage
        return FileStorageUtil.readList(FILE);
    }

    @Override
    public void saveAll(List<AuditLog> entities) {
        // overwrite audit log file with the provided list
        FileStorageUtil.writeList(FILE, entities);
    }

    @Override
    public void add(AuditLog entity) {
        // append one new audit entry and persist immediately
        List<AuditLog> logs = findAll();
        logs.add(entity);
        saveAll(logs);
    }
}
