package com.mycompany.crsproject.service;

import com.mycompany.crsproject.model.GradeRecord;
import com.mycompany.crsproject.model.Student;

import java.util.ArrayList;
import java.util.List;

public class EligibilityService {

    public double calculateCGPA(Student student) {
        // CGPA is a weighted average of grade points by credit hours
        if (student == null || student.getGrades() == null || student.getGrades().isEmpty()) return 0.0;

        double totalGradePointsTimesCredits = 0.0;
        int totalCredits = 0;

        for (GradeRecord gr : student.getGrades()) {
            if (gr == null || gr.getCourse() == null) continue;

            int credits = gr.getCourse().getCreditHours();
            if (credits <= 0) continue;

            double gp = gr.getGradePoint();
            totalGradePointsTimesCredits += gp * credits;
            totalCredits += credits;
        }

        if (totalCredits == 0) return 0.0;
        return totalGradePointsTimesCredits / totalCredits;
    }

    public int countFailedCourses(Student student) {
        // count how many course attempts are currently failed
        if (student == null || student.getGrades() == null) return 0;

        int failed = 0;
        for (GradeRecord gr : student.getGrades()) {
            if (gr == null) continue;
            if (!gr.isPassed()) failed++;
        }
        return failed;
    }

    public boolean isEligibleToProgress(Student student) {
        // eligibility rule: cgpa >= 2.0 and failed courses <= 3
        double cgpa = calculateCGPA(student);
        int failed = countFailedCourses(student);
        return cgpa >= 2.0 && failed <= 3;
    }

    public List<Student> listNotEligibleStudents(List<Student> students) {
        // filter list to only those who fail eligibility rules
        List<Student> result = new ArrayList<>();
        if (students == null) return result;

        for (Student s : students) {
            if (!isEligibleToProgress(s)) result.add(s);
        }
        return result;
    }

    public void updateEligibilityFlag(Student student) {
        // store eligibility result into the student object
        if (student == null) return;
        student.setEligibleNextLevel(isEligibleToProgress(student));
    }
}
