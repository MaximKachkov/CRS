package com.mycompany.crsproject;

import com.mycompany.crsproject.model.AssessmentComponentResult;
import com.mycompany.crsproject.model.AuditLog;
import com.mycompany.crsproject.model.Course;
import com.mycompany.crsproject.model.LoginLog;
import com.mycompany.crsproject.model.RecoveryPlan;
import com.mycompany.crsproject.model.Student;
import com.mycompany.crsproject.model.User;
import com.mycompany.crsproject.util.FileStorageUtil;

import java.util.List;

public class DebugDataViewer {

    public static void main(String[] args) {

        // load stored records directly from .dat files (for debugging only)
        List<User> users = FileStorageUtil.readList("users.dat");
        List<Student> students = FileStorageUtil.readList("students.dat");
        List<Course> courses = FileStorageUtil.readList("courses.dat");
        List<RecoveryPlan> plans = FileStorageUtil.readList("recovery_plans.dat");
        List<LoginLog> logs = FileStorageUtil.readList("login_logs.dat");
        List<AuditLog> auditLogs = FileStorageUtil.readList("audit_logs.dat");

        System.out.println("=== USERS ===");
        if (users != null) users.forEach(System.out::println);

        System.out.println("\n=== COURSES ===");
        if (courses != null) courses.forEach(System.out::println);

        System.out.println("\n=== STUDENTS ===");
        if (students != null) {
            for (Student s : students) {
                System.out.println(s + " program=" + safe(s.getProgram()) + " Y" + s.getYear() + " S" + s.getSemester());

                if (s.getGrades() == null) continue;

                s.getGrades().forEach(gr -> {
                    String courseCode = gr.getCourse() == null ? "?" : safe(gr.getCourse().getCourseCode());
                    int creditHours = gr.getCourse() == null ? 0 : gr.getCourse().getCreditHours();

                    // print a compact summary line per grade record
                    System.out.println("  " + courseCode
                            + " Grade=" + (gr.getGrade() == null ? "?" : gr.getGrade().name())
                            + " GP=" + gr.getGradePoint()
                            + " CH=" + creditHours
                            + " Passed=" + gr.isPassed()
                            + " Y=" + gr.getYearOfStudy()
                            + " S=" + gr.getSemester()
                    );

                    if (gr.getComponentResults() == null || gr.getComponentResults().isEmpty()) return;

                    // print component breakdown only if it exists
                    System.out.println("    Components:");
                    for (AssessmentComponentResult r : gr.getComponentResults()) {
                        System.out.println("      " + safe(r.getComponentName())
                                + " weight=" + r.getWeightage()
                                + " passed=" + r.isPassed());
                    }
                });
            }
        }

        System.out.println("\n=== RECOVERY PLANS ===");
        if (plans != null) {
            plans.forEach(p -> {
                String studentId = p.getStudent() == null ? "?" : safe(p.getStudent().getStudentId());
                String courseCode = p.getCourse() == null ? "?" : safe(p.getCourse().getCourseCode());

                int taskCount = p.getTasks() == null ? 0 : p.getTasks().size();
                int recCount = p.getRecommendations() == null ? 0 : p.getRecommendations().size();

                // show a short one-line status per recovery plan
                System.out.println(
                        "Student=" + studentId
                                + " | Course=" + courseCode
                                + " | Attempt=" + p.getAttemptNumber()
                                + " | Tasks=" + taskCount
                                + " | Recs=" + recCount
                                + " | Result=" + (p.getResult() == null ? "NONE" : p.getResult().toString())
                );
            });
        }

        System.out.println("\n=== LOGIN LOGS ===");
        if (logs != null) {
            // show each login/logout pair for quick checking
            logs.forEach(l -> System.out.println(
                    safe(l.getUsername()) + " login=" + l.getLoginTime() + " logout=" + l.getLogoutTime()
            ));
        }

        System.out.println("\n=== AUDIT LOGS ===");
        if (auditLogs == null || auditLogs.isEmpty()) {
            System.out.println("No audit logs found");
        } else {
            auditLogs.forEach(System.out::println);
        }
    }

    private static String safe(String v) {
        // keep prints null-safe without changing stored values
        return v == null ? "" : v;
    }
}
