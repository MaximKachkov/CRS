package com.mycompany.crsproject.service;

import com.mycompany.crsproject.model.Course;
import com.mycompany.crsproject.model.CourseComponent;
import com.mycompany.crsproject.repository.CourseRepository;
import com.mycompany.crsproject.util.ValidationUtil;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CourseService {

    private final CourseRepository courseRepository;
    private final AuthorizationService authorizationService;

    public CourseService() {
        // default wiring for normal app usage
        this.courseRepository = new CourseRepository();
        this.authorizationService = new AuthorizationService();
    }

    public CourseService(CourseRepository courseRepository) {
        // constructor for testing / manual wiring
        this.courseRepository = courseRepository;
        this.authorizationService = new AuthorizationService();
    }

    // VIEW
    public List<Course> getAllCourses() {
        // staff-only view
        authorizationService.requireCourseView(SessionContext.getCurrentUser());
        return courseRepository.findAll();
    }

    public Course findByCode(String courseCode) {
        // staff-only view
        authorizationService.requireCourseView(SessionContext.getCurrentUser());

        String cc = (courseCode == null) ? "" : courseCode.trim();
        if (cc.isEmpty()) return null;
        return courseRepository.findByCode(cc);
    }

    // MANAGE (Course Admin only)
    public void addCourse(Course course) {
        // restricted to Course Admin
        authorizationService.requireCourseManagement(SessionContext.getCurrentUser());

        if (course == null) throw new ServiceException("Course cannot be null");

        // enforce basic field validation
        course.setCourseCode(ValidationUtil.requireNonBlank(course.getCourseCode(), "Course code"));
        course.setCourseTitle(ValidationUtil.requireNonBlank(course.getCourseTitle(), "Course title"));
        course.setCreditHours(ValidationUtil.requireMin(course.getCreditHours(), 1, "Credit hours"));

        // prevent duplicate course codes
        if (courseRepository.findByCode(course.getCourseCode()) != null) {
            throw new ServiceException("Course code already exists");
        }

        // ensure components make sense before saving
        validateComponents(course.getComponents());
        courseRepository.add(course);
    }

    public boolean updateCourse(Course updated) {
        // restricted to Course Admin
        authorizationService.requireCourseManagement(SessionContext.getCurrentUser());

        if (updated == null) throw new ServiceException("Course cannot be null");

        // course code is used as identity key
        String code = ValidationUtil.requireNonBlank(updated.getCourseCode(), "Course code");

        Course existing = courseRepository.findByCode(code);
        if (existing == null) {
            throw new ServiceException("Course not found: " + code);
        }

        // only update fields that were provided
        if (updated.getCourseTitle() != null) {
            existing.setCourseTitle(ValidationUtil.requireNonBlank(updated.getCourseTitle(), "Course title"));
        }

        if (updated.getCreditHours() > 0) {
            existing.setCreditHours(ValidationUtil.requireMin(updated.getCreditHours(), 1, "Credit hours"));
        }

        if (updated.getComponents() != null && !updated.getComponents().isEmpty()) {
            validateComponents(updated.getComponents());
            existing.setComponents(updated.getComponents());
        }

        return courseRepository.update(existing);
    }

    public void saveAll(List<Course> courses) {
        // bulk save is still restricted to Course Admin
        authorizationService.requireCourseManagement(SessionContext.getCurrentUser());
        if (courses == null) throw new ServiceException("Courses list cannot be null");
        courseRepository.saveAll(courses);
    }

    private void validateComponents(List<CourseComponent> components) {
        // components define grading rules, so they must exist
        if (components == null || components.isEmpty()) {
            throw new ServiceException("Course must define assessment components");
        }

        double sum = 0.0;
        Set<String> names = new HashSet<>();

        for (CourseComponent c : components) {
            if (c == null) throw new ServiceException("Course component cannot be null");

            String name = c.getComponentName() == null ? "" : c.getComponentName().trim();
            if (name.isEmpty()) throw new ServiceException("Component name is required");

            // prevent duplicates like "Exam" + "exam"
            String key = name.toLowerCase();
            if (!names.add(key)) {
                throw new ServiceException("Duplicate component name: " + name);
            }

            // weightage must be in a valid range (0..1)
            double w = c.getWeightage();
            if (w <= 0 || w > 1) {
                throw new ServiceException("Component weightage must be between 0 and 1 for: " + name);
            }

            sum += w;
        }

        // weightages must total 1.0 so calculations remain correct
        if (Math.abs(sum - 1.0) > 0.0001) {
            throw new ServiceException("Component weightages must sum to 1.0. Current sum=" + sum);
        }
    }
}
