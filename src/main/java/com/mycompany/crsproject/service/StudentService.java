package com.mycompany.crsproject.service;

import com.mycompany.crsproject.model.Student;
import com.mycompany.crsproject.repository.StudentRepository;
import com.mycompany.crsproject.util.ValidationUtil;

import java.util.List;

public class StudentService {

    private final StudentRepository studentRepository;
    private final AuthorizationService authorizationService;

    public StudentService() {
        // default wiring for normal app usage
        this.studentRepository = new StudentRepository();
        this.authorizationService = new AuthorizationService();
    }

    public StudentService(StudentRepository studentRepository) {
        // constructor for testing / manual wiring
        this.studentRepository = studentRepository;
        this.authorizationService = new AuthorizationService();
    }

    // VIEW
    public List<Student> getAllStudents() {
        // staff-only view
        authorizationService.requireStudentView(SessionContext.getCurrentUser());
        return studentRepository.findAll();
    }

    public Student findByStudentId(String studentId) {
        // staff-only view
        authorizationService.requireStudentView(SessionContext.getCurrentUser());

        String sid = (studentId == null) ? "" : studentId.trim();
        if (sid.isEmpty()) return null;
        return studentRepository.findByStudentId(sid);
    }

    // MANAGE (Course Admin + Academic Officer)
    public void addStudent(Student student) {
        // restricted to Course Admin + Academic Officer
        authorizationService.requireStudentManagement(SessionContext.getCurrentUser());
        validateStudent(student);

        // prevent duplicate student IDs
        if (studentRepository.findByStudentId(student.getStudentId()) != null) {
            throw new ServiceException("Student ID already exists");
        }

        studentRepository.add(student);
    }

    public boolean updateStudent(Student updated) {
        // restricted to Course Admin + Academic Officer
        authorizationService.requireStudentManagement(SessionContext.getCurrentUser());

        if (updated == null) throw new ServiceException("Student cannot be null");

        // student ID identifies the record to update
        String sid = ValidationUtil.requireNonBlank(updated.getStudentId(), "Student ID");

        Student existing = studentRepository.findByStudentId(sid);
        if (existing == null) {
            throw new ServiceException("Student not found: " + sid);
        }

        // only update fields that were provided
        if (updated.getName() != null) {
            existing.setName(ValidationUtil.requireNonBlank(updated.getName(), "Student name"));
        }
        if (updated.getProgram() != null) {
            existing.setProgram(ValidationUtil.requireNonBlank(updated.getProgram(), "Program"));
        }

        if (updated.getYear() > 0) {
            existing.setYear(ValidationUtil.requireMin(updated.getYear(), 1, "Year"));
        }
        if (updated.getSemester() > 0) {
            existing.setSemester(ValidationUtil.requireMin(updated.getSemester(), 1, "Semester"));
        }

        // grades can be replaced in bulk if provided
        if (updated.getGrades() != null) {
            existing.setGrades(updated.getGrades());
        }

        return studentRepository.update(existing);
    }

    public void saveAll(List<Student> students) {
        // bulk save is still restricted
        authorizationService.requireStudentManagement(SessionContext.getCurrentUser());
        if (students == null) throw new ServiceException("Students list cannot be null");
        studentRepository.saveAll(students);
    }

    private void validateStudent(Student s) {
        // force validation through setters
        if (s == null) throw new ServiceException("Student cannot be null");

        s.setStudentId(ValidationUtil.requireNonBlank(s.getStudentId(), "Student ID"));
        s.setName(ValidationUtil.requireNonBlank(s.getName(), "Student name"));
        s.setProgram(ValidationUtil.requireNonBlank(s.getProgram(), "Program"));

        s.setYear(ValidationUtil.requireMin(s.getYear(), 1, "Year"));
        s.setSemester(ValidationUtil.requireMin(s.getSemester(), 1, "Semester"));

        // normalize grades list to non-null inside model
        if (s.getGrades() == null) {
            s.setGrades(null);
        }
    }
}
