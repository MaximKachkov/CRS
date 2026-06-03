package com.mycompany.crsproject.ui.tablemodels;

import com.mycompany.crsproject.model.AcademicPerformanceReport;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class ReportLineTableModel extends AbstractTableModel {

    private final String[] cols = {"Course Code", "Course Title", "Credit Hours", "Grade", "Grade Point"};
    private List<AcademicPerformanceReport.CourseLine> lines = new ArrayList<>();

    public void setLines(List<AcademicPerformanceReport.CourseLine> lines) {
        this.lines = (lines == null) ? new ArrayList<>() : new ArrayList<>(lines); // defensive copy for Swing table
        fireTableDataChanged(); // repaint after report regeneration
    }

    @Override public int getRowCount() { return lines.size(); }
    @Override public int getColumnCount() { return cols.length; }
    @Override public String getColumnName(int column) { return cols[column]; }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        AcademicPerformanceReport.CourseLine l = lines.get(rowIndex); // rows come directly from current report lines
        return switch (columnIndex) {
            case 0 -> safe(l.getCourseCode());
            case 1 -> safe(l.getCourseTitle());
            case 2 -> l.getCreditHours();
            case 3 -> safe(l.getGrade());
            case 4 -> l.getGradePoint();
            default -> "";
        };
    }

    private String safe(String v) { return v == null ? "" : v; }
}
