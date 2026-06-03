package com.mycompany.crsproject.ui.tablemodels;

import com.mycompany.crsproject.model.Course;
import com.mycompany.crsproject.model.CourseComponent;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class CourseTableModel extends AbstractTableModel {

    private final String[] cols = {"Code", "Title", "Credit Hours", "Components"};
    private List<Course> courses = new ArrayList<>();

    public void setCourses(List<Course> courses) {
        this.courses = (courses == null) ? new ArrayList<>() : new ArrayList<>(courses); // defensive copy for UI safety
        fireTableDataChanged(); // refresh table after data swap
    }

    public Course getCourseAt(int row) {
        if (row < 0 || row >= courses.size()) return null;
        return courses.get(row);
    }

    @Override public int getRowCount() { return courses.size(); }
    @Override public int getColumnCount() { return cols.length; }
    @Override public String getColumnName(int column) { return cols[column]; }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Course c = getCourseAt(rowIndex);
        if (c == null) return "";
        return switch (columnIndex) {
            case 0 -> safe(c.getCourseCode());
            case 1 -> safe(c.getCourseTitle());
            case 2 -> c.getCreditHours();
            case 3 -> componentsSummary(c.getComponents()); // show compact components list in one cell
            default -> "";
        };
    }

    private String componentsSummary(List<CourseComponent> comps) {
        if (comps == null || comps.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (CourseComponent cc : comps) {
            if (cc == null) continue;
            if (sb.length() > 0) sb.append(", ");
            sb.append(cc.getComponentName()).append("=").append(cc.getWeightage());
        }
        return sb.toString();
    }

    private String safe(String v) { return v == null ? "" : v; }
}
