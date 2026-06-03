package com.mycompany.crsproject.repository;

import com.mycompany.crsproject.model.Course;
import com.mycompany.crsproject.util.FileStorageUtil;

import java.util.ArrayList;
import java.util.List;

public class CourseRepository implements Repository<Course> {

    private static final String FILE = "courses.dat";

    @Override
    public List<Course> findAll() {
        // always return a usable list (avoid null checks everywhere)
        List<Course> courses = FileStorageUtil.readList(FILE);
        return courses == null ? new ArrayList<>() : courses;
    }

    @Override
    public void saveAll(List<Course> courses) {
        // persist courses list (store empty list instead of null)
        FileStorageUtil.writeList(FILE, courses == null ? new ArrayList<>() : courses);
    }

    @Override
    public void add(Course course) {
        // ignore null inserts to keep stored data clean
        if (course == null) return;
        List<Course> courses = findAll();
        courses.add(course);
        saveAll(courses);
    }

    public Course findByCode(String courseCode) {
        // find course by code (case-insensitive, trimmed)
        if (courseCode == null || courseCode.isBlank()) return null;
        String key = courseCode.trim();

        for (Course c : findAll()) {
            if (c == null || c.getCourseCode() == null) continue;
            if (c.getCourseCode().trim().equalsIgnoreCase(key)) {
                return c;
            }
        }
        return null;
    }

    public boolean update(Course updatedCourse) {
        // replace existing course record that matches by course code
        if (updatedCourse == null) return false;
        if (updatedCourse.getCourseCode() == null || updatedCourse.getCourseCode().isBlank()) return false;

        String key = updatedCourse.getCourseCode().trim();

        List<Course> courses = findAll();
        for (int i = 0; i < courses.size(); i++) {
            Course existing = courses.get(i);
            if (existing == null || existing.getCourseCode() == null) continue;

            if (existing.getCourseCode().trim().equalsIgnoreCase(key)) {
                courses.set(i, updatedCourse);
                saveAll(courses); // persist update immediately
                return true;
            }
        }
        return false;
    }
}
