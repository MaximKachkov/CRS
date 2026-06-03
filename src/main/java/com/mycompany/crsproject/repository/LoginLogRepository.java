package com.mycompany.crsproject.repository;

import com.mycompany.crsproject.model.LoginLog;
import com.mycompany.crsproject.util.FileStorageUtil;

import java.util.List;

public class LoginLogRepository implements Repository<LoginLog> {

    private static final String FILE = "login_logs.dat";

    @Override
    public List<LoginLog> findAll() {
        // read login logs from storage
        return FileStorageUtil.readList(FILE);
    }

    @Override
    public void saveAll(List<LoginLog> logs) {
        // overwrite login log file
        FileStorageUtil.writeList(FILE, logs);
    }

    @Override
    public void add(LoginLog log) {
        // append one login log and persist immediately
        List<LoginLog> logs = findAll();
        logs.add(log);
        saveAll(logs);
    }
}
