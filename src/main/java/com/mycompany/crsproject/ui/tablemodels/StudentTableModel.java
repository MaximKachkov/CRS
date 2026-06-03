package com.mycompany.crsproject.ui.tablemodels;

import com.mycompany.crsproject.model.Student;
import com.mycompany.crsproject.service.EligibilityService;
import com.mycompany.crsproject.ui.AppContext;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class StudentTableModel extends AbstractTableModel {

    private final String[] cols = {"ID", "Name", "Program", "Year", "Semester", "CGPA", "Failed", "Eligible"};
    private List<Student> students = new ArrayList<>();

    private final EligibilityService eligibilityService = new EligibilityService(); // used for derived columns (CGPA/failed/eligible)
    private final AppContext ctx;

    public StudentTableModel(AppContext ctx) {
        this.ctx = ctx; // kept for future extension (even if not used directly here)
    }

    public void setStudents(List<Student> students) {
        this.students = (students == null) ? new ArrayList<>() : new ArrayList<>(students); // defensive copy for Swing
        fireTableDataChanged(); // repaint after list update
    }

    public Student getStudentAt(int row) {
        if (row < 0 || row >= students.size()) return null;
        return students.get(row);
    }

    @Override public int getRowCount() { return students.size(); }
    @Override public int getColumnCount() { return cols.length; }
    @Override public String getColumnName(int column) { return cols[column]; }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Student s = getStudentAt(rowIndex);
        if (s == null) return "";

        // compute derived values per row (depends on student's grade records)
        double cgpa = eligibilityService.calculateCGPA(s);
        int failed = eligibilityService.countFailedCourses(s);
        boolean eligible = eligibilityService.isEligibleToProgress(s);

        return switch (columnIndex) {
            case 0 -> safe(s.getStudentId());
            case 1 -> safe(s.getName());
            case 2 -> safe(s.getProgram());
            case 3 -> s.getYear();
            case 4 -> s.getSemester();
            case 5 -> String.format("%.2f", cgpa);
            case 6 -> failed;
            case 7 -> eligible ? "YES" : "NO";
            default -> "";
        };
    }

    private String safe(String v) { return v == null ? "" : v; }
}
