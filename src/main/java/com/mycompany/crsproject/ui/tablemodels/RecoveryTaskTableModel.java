package com.mycompany.crsproject.ui.tablemodels;

import com.mycompany.crsproject.model.RecoveryTask;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class RecoveryTaskTableModel extends AbstractTableModel {

    private final String[] cols = {"Description", "Week Start", "Week End", "Status", "Completed At"};
    private List<RecoveryTask> tasks = new ArrayList<>();

    public void setTasks(List<RecoveryTask> tasks) {
        this.tasks = (tasks == null) ? new ArrayList<>() : new ArrayList<>(tasks); // replace table contents safely
        fireTableDataChanged(); // refresh UI
    }

    public RecoveryTask getTaskAt(int row) {
        if (row < 0 || row >= tasks.size()) return null;
        return tasks.get(row);
    }

    @Override public int getRowCount() { return tasks.size(); }
    @Override public int getColumnCount() { return cols.length; }
    @Override public String getColumnName(int column) { return cols[column]; }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        RecoveryTask t = getTaskAt(rowIndex);
        if (t == null) return "";
        return switch (columnIndex) {
            case 0 -> safe(t.getDescription());
            case 1 -> t.getWeekStart();
            case 2 -> t.getWeekEnd();
            case 3 -> t.getStatus() == null ? "" : t.getStatus().name(); // show enum name safely
            case 4 -> t.getCompletedAt() == null ? "" : t.getCompletedAt().toString();
            default -> "";
        };
    }

    private String safe(String v) { return v == null ? "" : v; }
}
