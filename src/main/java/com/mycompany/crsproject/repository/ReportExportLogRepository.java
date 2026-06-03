package com.mycompany.crsproject.repository;

import com.mycompany.crsproject.model.ReportExportLog;
import com.mycompany.crsproject.util.FileStorageUtil;

import java.util.ArrayList;
import java.util.List;

public class ReportExportLogRepository implements Repository<ReportExportLog> {

    private static final String FILE = "report_exports.dat";

    @Override
    public List<ReportExportLog> findAll() {
        // read report export history from storage
        return FileStorageUtil.readList(FILE);
    }

    @Override
    public void saveAll(List<ReportExportLog> items) {
        // overwrite report exports file with the provided list
        FileStorageUtil.writeList(FILE, items);
    }

    @Override
    public void add(ReportExportLog item) {
        // append one export log entry and persist immediately
        List<ReportExportLog> logs = findAll();
        logs.add(item);
        saveAll(logs);
    }

    public List<ReportExportLog> findByStudentId(String studentId) {
        // return all exports for a specific student (useful for history screens)
        if (studentId == null || studentId.isBlank()) return new ArrayList<>();
        List<ReportExportLog> result = new ArrayList<>();
        for (ReportExportLog log : findAll()) {
            if (log != null && log.getStudentId() != null && log.getStudentId().equalsIgnoreCase(studentId)) {
                result.add(log);
            }
        }
        return result;
    }
}
