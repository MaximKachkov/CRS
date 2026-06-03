package com.mycompany.crsproject.repository;

import com.mycompany.crsproject.model.Enrollment;
import com.mycompany.crsproject.util.FileStorageUtil;

import java.util.ArrayList;
import java.util.List;

public class EnrollmentRepository implements Repository<Enrollment> {

    private static final String FILE = "enrollments.dat";

    @Override
    public List<Enrollment> findAll() {
        // read enrollments from storage (can be null if file not created yet)
        return FileStorageUtil.readList(FILE);
    }

    @Override
    public void saveAll(List<Enrollment> entities) {
        // persist enrollment list as-is
        FileStorageUtil.writeList(FILE, entities);
    }

    @Override
    public void add(Enrollment entity) {
        // append one enrollment and persist immediately
        List<Enrollment> list = findAll();
        if (list == null) list = new ArrayList<>();
        list.add(entity);
        saveAll(list);
    }

    public Enrollment findByStudentAndTerm(String studentId, int yearOfStudy, int semester) {
        // lookup by student + year + semester (to prevent duplicate registrations)
        List<Enrollment> list = findAll();
        if (list == null) return null;

        String sid = (studentId == null) ? "" : studentId.trim();
        if (sid.isEmpty()) return null;

        for (Enrollment e : list) {
            if (e == null) continue;
            if (e.getStudentId() == null) continue;

            if (norm(e.getStudentId()).equals(norm(sid))
                    && e.getYearOfStudy() == yearOfStudy
                    && e.getSemester() == semester) {
                return e;
            }
        }
        return null;
    }

    private String norm(String v) {
        // normalize comparisons to avoid case/space issues
        return v == null ? "" : v.trim().toLowerCase();
    }
}
