package com.mycompany.crsproject.util;

import com.mycompany.crsproject.model.AuditLog;
import com.mycompany.crsproject.model.EmailNotificationLog;
import com.mycompany.crsproject.model.Enrollment;
import com.mycompany.crsproject.model.ReportExportLog;
import com.mycompany.crsproject.model.RecoveryPlan;
import com.mycompany.crsproject.model.RecoveryRecommendation;
import com.mycompany.crsproject.model.Student;
import com.mycompany.crsproject.model.User;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class IdGeneratorUtil {

    private static final AtomicInteger USER_COUNTER = new AtomicInteger(0);
    private static final AtomicInteger STUDENT_COUNTER = new AtomicInteger(0);
    private static final AtomicInteger ENROLLMENT_COUNTER = new AtomicInteger(0);
    private static final AtomicInteger RECOMMENDATION_COUNTER = new AtomicInteger(0);

    private static final Map<String, AtomicInteger> PREFIX_COUNTERS = new ConcurrentHashMap<>();

    private static volatile boolean initialized = false;

    private static final Pattern TRAILING_NUMBER = Pattern.compile("(\\D+)(\\d+)$");

    private IdGeneratorUtil() {}

    public static void initializeFromStoredData() {
        if (initialized) return;

        synchronized (IdGeneratorUtil.class) {
            if (initialized) return;

            // sync each counter with the max value currently stored on disk
            syncUserCounter();
            syncStudentCounter();
            syncEnrollmentCounter();
            syncRecommendationCounterFromPlans();

            // sync any extra prefixes used by log entities
            syncPrefixCounterFromReportExports();
            syncPrefixCounterFromEmailLogs();
            syncPrefixCounterFromAuditLogs();

            initialized = true; // prevent repeating the expensive scan
        }
    }

    private static void syncUserCounter() {
        List<User> users = FileStorageUtil.readList("users.dat");
        int max = 0;
        for (User u : users) {
            max = Math.max(max, extractNumber(u == null ? null : u.getId(), "U"));
        }
        USER_COUNTER.set(max);
    }

    private static void syncStudentCounter() {
        List<Student> students = FileStorageUtil.readList("students.dat");
        int max = 0;
        for (Student s : students) {
            max = Math.max(max, extractNumber(s == null ? null : s.getStudentId(), "S"));
        }
        STUDENT_COUNTER.set(max);
    }

    private static void syncEnrollmentCounter() {
        List<Enrollment> enrollments = FileStorageUtil.readList("enrollments.dat");
        int max = 0;
        for (Enrollment e : enrollments) {
            max = Math.max(max, extractNumber(e == null ? null : e.getEnrollmentId(), "EN"));
        }
        ENROLLMENT_COUNTER.set(max);
    }

    private static void syncRecommendationCounterFromPlans() {
        List<RecoveryPlan> plans = FileStorageUtil.readList("recovery_plans.dat");
        int max = 0;
        for (RecoveryPlan p : plans) {
            if (p == null) continue;
            List<RecoveryRecommendation> recs = p.getRecommendations();
            if (recs == null) continue;
            for (RecoveryRecommendation r : recs) {
                max = Math.max(max, extractNumber(r == null ? null : r.getRecommendationId(), "REC"));
            }
        }
        RECOMMENDATION_COUNTER.set(max);
    }

    private static void syncPrefixCounterFromReportExports() {
        List<ReportExportLog> list = FileStorageUtil.readList("report_exports.dat");
        int max = 0;
        for (ReportExportLog log : list) {
            max = Math.max(max, extractNumber(log == null ? null : log.getId(), "RPT"));
        }
        PREFIX_COUNTERS.computeIfAbsent("RPT", k -> new AtomicInteger(0)).set(max);
    }

    private static void syncPrefixCounterFromEmailLogs() {
        List<EmailNotificationLog> list = FileStorageUtil.readList("email_logs.dat");
        int max = 0;
        for (EmailNotificationLog log : list) {
            max = Math.max(max, extractNumber(log == null ? null : log.getId(), "EML"));
        }
        PREFIX_COUNTERS.computeIfAbsent("EML", k -> new AtomicInteger(0)).set(max);
    }

    private static void syncPrefixCounterFromAuditLogs() {
        List<AuditLog> list = FileStorageUtil.readList("audit_logs.dat");
        int max = 0;
        for (AuditLog log : list) {
            max = Math.max(max, extractNumber(log == null ? null : log.getId(), "AUD"));
        }
        PREFIX_COUNTERS.computeIfAbsent("AUD", k -> new AtomicInteger(0)).set(max);
    }

    private static int extractNumber(String id, String expectedPrefix) {
        if (id == null) return 0;

        String trimmed = id.trim().toUpperCase();
        if (!trimmed.startsWith(expectedPrefix)) return 0;

        Matcher m = TRAILING_NUMBER.matcher(trimmed);
        if (!m.find()) return 0;

        try {
            return Integer.parseInt(m.group(2)); // numeric tail of the id (e.g., U012 -> 12)
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    public static String nextUserId() {
        return String.format("U%03d", USER_COUNTER.incrementAndGet()); // sequential user IDs
    }

    public static String nextStudentId() {
        return String.format("S%03d", STUDENT_COUNTER.incrementAndGet()); // sequential student IDs
    }

    public static String nextEnrollmentId() {
        return String.format("EN%03d", ENROLLMENT_COUNTER.incrementAndGet()); // sequential enrollment IDs
    }

    public static String nextRecommendationId() {
        return String.format("REC%03d", RECOMMENDATION_COUNTER.incrementAndGet()); // sequential recommendation IDs
    }

    public static String newId(String prefix) {
        if (prefix == null || prefix.isBlank()) {
            prefix = "ID"; // fallback prefix if caller passes nothing
        }
        String p = prefix.trim().toUpperCase();
        AtomicInteger counter = PREFIX_COUNTERS.computeIfAbsent(p, k -> new AtomicInteger(0)); // per-prefix counter
        return String.format("%s%03d", p, counter.incrementAndGet());
    }
}
    