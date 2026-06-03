package com.mycompany.crsproject.ui.tablemodels;

import com.mycompany.crsproject.model.RecoveryRecommendation;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class RecoveryRecommendationTableModel extends AbstractTableModel {

    private final String[] cols = {"ID", "Text", "By Role", "Created At"};
    private List<RecoveryRecommendation> recs = new ArrayList<>();

    public void setRecommendations(List<RecoveryRecommendation> recs) {
        this.recs = (recs == null) ? new ArrayList<>() : new ArrayList<>(recs); // defensive copy so table view is stable
        fireTableDataChanged(); // repaint table after data change
    }

    public RecoveryRecommendation getRecommendationAt(int row) {
        if (row < 0 || row >= recs.size()) return null;
        return recs.get(row);
    }

    @Override public int getRowCount() { return recs.size(); }
    @Override public int getColumnCount() { return cols.length; }
    @Override public String getColumnName(int column) { return cols[column]; }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        RecoveryRecommendation r = getRecommendationAt(rowIndex);
        if (r == null) return "";
        return switch (columnIndex) {
            case 0 -> safe(r.getRecommendationId());
            case 1 -> safe(r.getText());
            case 2 -> safe(r.getByRoleCode());
            case 3 -> r.getCreatedAt() == null ? "" : r.getCreatedAt().toString(); // avoid null timestamp crashes
            default -> "";
        };
    }

    private String safe(String v) { return v == null ? "" : v; }
}
