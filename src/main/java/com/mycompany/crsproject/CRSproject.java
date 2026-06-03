package com.mycompany.crsproject;

import com.mycompany.crsproject.model.*;
import com.mycompany.crsproject.repository.CourseRepository;
import com.mycompany.crsproject.repository.StudentRepository;
import com.mycompany.crsproject.repository.UserRepository;
import com.mycompany.crsproject.util.FileStorageUtil;
import com.mycompany.crsproject.util.IdGeneratorUtil;
import com.mycompany.crsproject.util.PasswordUtil;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class CRSproject {

    public static void main(String[] args) {

        String cmd = (args == null || args.length == 0) ? "seed" : safe(args[0]).toLowerCase();

        if ("reset".equals(cmd)) {
            resetAllDataFiles();
            System.out.println("All data files deleted. Run CRSproject again to seed fresh data.");
            return;
        }

        migrateAllData();
        IdGeneratorUtil.initializeFromStoredData();

        if ("migrate".equals(cmd)) {
            System.out.println("Migration completed.");
            return;
        }

        seedIfEmpty();
        System.out.println("=== DATA READY ===");
    }

    /* ========================= RESET ========================= */

    private static void resetAllDataFiles() {
        Path dir = FileStorageUtil.getDataDirectory();
        try (Stream<Path> s = Files.list(dir)) {
            s.filter(p -> p.getFileName().toString().endsWith(".dat"))
                    .forEach(p -> {
                        try {
                            Files.deleteIfExists(p);
                            System.out.println("Deleted: " + p.getFileName());
                        } catch (Exception e) {
                            System.out.println("Failed to delete " + p.getFileName()
                                    + " reason=" + e.getMessage());
                        }
                    });
        } catch (Exception e) {
            System.out.println("Reset failed: " + e.getMessage());
        }
    }

    /* ========================= MIGRATION ========================= */

    private static void migrateAllData() {
        migrateCourses();
        migrateStudents();
        migrateRecoveryPlans();
    }

    private static void migrateCourses() {
        List<Course> courses = FileStorageUtil.readList("courses.dat");
        if (courses == null) courses = new ArrayList<>();

        boolean changed = false;
        for (Course c : courses) {
            if (c != null && c.getComponents() == null) {
                c.setComponents(new ArrayList<>());
                changed = true;
            }
        }

        if (changed) {
            FileStorageUtil.writeList("courses.dat", courses);
        }
    }

    private static void migrateStudents() {
        List<Student> students = FileStorageUtil.readList("students.dat");
        if (students == null) students = new ArrayList<>();

        boolean changed = false;

        for (Student s : students) {
            if (s == null) continue;

            if (s.getGrades() == null) {
                s.setGrades(new ArrayList<>());
                changed = true;
            }

            for (GradeRecord gr : s.getGrades()) {
                if (gr != null && gr.getComponentResults() == null) {
                    gr.setComponentResults(new ArrayList<>());
                    changed = true;
                }
            }
        }

        if (changed) {
            FileStorageUtil.writeList("students.dat", students);
        }
    }

    private static void migrateRecoveryPlans() {
        List<RecoveryPlan> plans = FileStorageUtil.readList("recovery_plans.dat");
        if (plans == null) plans = new ArrayList<>();

        boolean changed = false;

        for (RecoveryPlan p : plans) {
            if (p == null) continue;

            if (p.getTasks() == null) {
                p.setTasks(new ArrayList<>());
                changed = true;
            }

            if (p.getRecommendations() == null) {
                p.setRecommendations(new ArrayList<>());
                changed = true;
            }

            p.recalcProgress();
        }

        if (changed) {
            FileStorageUtil.writeList("recovery_plans.dat", plans);
        }
    }

    /* ========================= SEEDING ========================= */

    private static void seedIfEmpty() {

        UserRepository userRepo = new UserRepository();
        CourseRepository courseRepo = new CourseRepository();
        StudentRepository studentRepo = new StudentRepository();

        /* ---------- USERS ---------- */
        if (userRepo.findAll().isEmpty()) {

            userRepo.add(new SystemAdmin(
                    IdGeneratorUtil.nextUserId(),
                    "admin",
                    PasswordUtil.hashPassword("admin123"),
                    "System Administrator",
                    "admin@crs.edu",
                    true
            ));

            userRepo.add(new CourseAdministrator(
                    IdGeneratorUtil.nextUserId(),
                    "courseadmin",
                    PasswordUtil.hashPassword("ca123"),
                    "Course Administrator",
                    "courses@crs.edu",
                    true
            ));

            userRepo.add(new AcademicOfficer(
                    IdGeneratorUtil.nextUserId(),
                    "officer",
                    PasswordUtil.hashPassword("ao123"),
                    "Academic Officer",
                    "academic@crs.edu",
                    true
            ));

            userRepo.add(new Instructor(
                    IdGeneratorUtil.nextUserId(),
                    "instructor1",
                    PasswordUtil.hashPassword("ins123"),
                    "Dr. Lim Wei Chen",
                    "limwc@crs.edu",
                    true
            ));

            userRepo.add(new Instructor(
                    IdGeneratorUtil.nextUserId(),
                    "instructor2",
                    PasswordUtil.hashPassword("ins123"),
                    "Dr. Aisha Rahman",
                    "aisha@crs.edu",
                    true
            ));

            System.out.println("Seeded realistic users");
        }

        /* ---------- COURSES ---------- */
        if (courseRepo.findAll().isEmpty()) {

            Course c1 = new Course("CSC101", "Programming Fundamentals", 3);
            c1.getComponents().add(new CourseComponent("Assignment", 0.3));
            c1.getComponents().add(new CourseComponent("Midterm", 0.3));
            c1.getComponents().add(new CourseComponent("Final Exam", 0.4));

            Course c2 = new Course("CSC202", "Object Oriented Programming", 3);
            c2.getComponents().add(new CourseComponent("Project", 0.4));
            c2.getComponents().add(new CourseComponent("Final Exam", 0.6));

            Course c3 = new Course("MAT102", "Discrete Mathematics", 4);
            c3.getComponents().add(new CourseComponent("Assignment", 0.4));
            c3.getComponents().add(new CourseComponent("Final Exam", 0.6));

            Course c4 = new Course("CSC305", "Software Engineering", 4);
            c4.getComponents().add(new CourseComponent("Group Project", 0.5));
            c4.getComponents().add(new CourseComponent("Final Exam", 0.5));

            courseRepo.add(c1);
            courseRepo.add(c2);
            courseRepo.add(c3);
            courseRepo.add(c4);

            System.out.println("Seeded realistic courses");
        }

        /* ---------- STUDENTS + GRADES ---------- */
        if (studentRepo.findAll().isEmpty()) {

            CourseRepository cr = new CourseRepository();
            Course csc101 = cr.findByCode("CSC101");
            Course csc202 = cr.findByCode("CSC202");
            Course mat102 = cr.findByCode("MAT102");
            Course csc305 = cr.findByCode("CSC305");

            Student s1 = new Student("S001", "Alex Tan", "Bachelor of Computer Science", 1, 1);
            Student s2 = new Student("S002", "Nina Lee", "Bachelor of Computer Science", 1, 2);
            Student s3 = new Student("S003", "Muhammad Amir", "Bachelor of Software Engineering", 2, 1);
            Student s4 = new Student("S004", "Siti Nur Aisyah", "Bachelor of Computer Science", 2, 2);

            if (csc101 != null) {
                GradeRecord gr = new GradeRecord(csc101, GradeScale.F, 1, 1);
                gr.getComponentResults().add(new AssessmentComponentResult("Assignment", 0.3, false));
                gr.getComponentResults().add(new AssessmentComponentResult("Midterm", 0.3, false));
                gr.getComponentResults().add(new AssessmentComponentResult("Final Exam", 0.4, false));
                s1.getGrades().add(gr);
            }

            if (mat102 != null) {
                GradeRecord gr = new GradeRecord(mat102, GradeScale.C, 1, 2);
                gr.getComponentResults().add(new AssessmentComponentResult("Assignment", 0.4, true));
                gr.getComponentResults().add(new AssessmentComponentResult("Final Exam", 0.6, true));
                s2.getGrades().add(gr);
            }

            if (csc202 != null) {
                GradeRecord gr = new GradeRecord(csc202, GradeScale.D, 2, 1);
                gr.getComponentResults().add(new AssessmentComponentResult("Project", 0.4, true));
                gr.getComponentResults().add(new AssessmentComponentResult("Final Exam", 0.6, false));
                s3.getGrades().add(gr);
            }

            if (csc305 != null) {
                GradeRecord gr = new GradeRecord(csc305, GradeScale.A, 2, 2);
                gr.getComponentResults().add(new AssessmentComponentResult("Group Project", 0.5, true));
                gr.getComponentResults().add(new AssessmentComponentResult("Final Exam", 0.5, true));
                s4.getGrades().add(gr);
            }

            studentRepo.add(s1);
            studentRepo.add(s2);
            studentRepo.add(s3);
            studentRepo.add(s4);

            System.out.println("Seeded realistic students with academic history");
        }
    }

    private static String safe(String v) {
        return v == null ? "" : v.trim();
    }
}
