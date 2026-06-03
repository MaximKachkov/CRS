package com.mycompany.crsproject.repository;

import com.mycompany.crsproject.model.Student;
import com.mycompany.crsproject.util.FileStorageUtil;

import java.util.ArrayList;
import java.util.List;

public class StudentRepository implements Repository<Student> {

    private static final String FILE = "students.dat";

    @Override
    public List<Student> findAll() {
        // always return a usable list (avoid null checks everywhere)
        List<Student> students = FileStorageUtil.readList(FILE);
        return students == null ? new ArrayList<>() : students;
    }

    @Override
    public void saveAll(List<Student> students) {
        // persist students list (store empty list instead of null)
        FileStorageUtil.writeList(FILE, students == null ? new ArrayList<>() : students);
    }

    @Override
    public void add(Student student) {
        // ignore null inserts to keep stored data clean
        if (student == null) return;
        List<Student> students = findAll();
        students.add(student);
        saveAll(students);
    }

    public Student findByStudentId(String studentId) {
        // find student by ID (case-insensitive, trimmed)
        if (studentId == null || studentId.isBlank()) return null;
        String key = studentId.trim();

        for (Student s : findAll()) {
            if (s == null || s.getStudentId() == null) continue;
            if (s.getStudentId().trim().equalsIgnoreCase(key)) {
                return s;
            }
        }
        return null;
    }

    public boolean update(Student updatedStudent) {
        // replace existing student record that matches by studentId
        if (updatedStudent == null) return false;
        if (updatedStudent.getStudentId() == null || updatedStudent.getStudentId().isBlank()) return false;

        String key = updatedStudent.getStudentId().trim();

        List<Student> students = findAll();
        for (int i = 0; i < students.size(); i++) {
            Student existing = students.get(i);
            if (existing == null || existing.getStudentId() == null) continue;

            if (existing.getStudentId().trim().equalsIgnoreCase(key)) {
                students.set(i, updatedStudent);
                saveAll(students); // persist update immediately
                return true;
            }
        }
        return false;
    }
}
