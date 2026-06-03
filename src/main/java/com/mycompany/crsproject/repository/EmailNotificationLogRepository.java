package com.mycompany.crsproject.repository;

import com.mycompany.crsproject.model.EmailNotificationLog;
import com.mycompany.crsproject.util.FileStorageUtil;

import java.util.List;

public class EmailNotificationLogRepository implements Repository<EmailNotificationLog> {

    private static final String FILE = "email_logs.dat";

    @Override
    public List<EmailNotificationLog> findAll() {
        // read all email sending logs from storage
        return FileStorageUtil.readList(FILE);
    }

    @Override
    public void saveAll(List<EmailNotificationLog> items) {
        // overwrite email log file with the provided list
        FileStorageUtil.writeList(FILE, items);
    }

    @Override
    public void add(EmailNotificationLog item) {
        // append one email log entry and persist immediately
        List<EmailNotificationLog> logs = findAll();
        logs.add(item);
        saveAll(logs);
    }
}
