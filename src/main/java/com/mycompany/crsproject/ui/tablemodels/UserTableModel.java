package com.mycompany.crsproject.ui.tablemodels;

import com.mycompany.crsproject.model.User;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class UserTableModel extends AbstractTableModel {

    private final String[] cols = {"ID", "Username", "Full Name", "Email", "Role", "Active"};
    private List<User> users = new ArrayList<>();

    public void setUsers(List<User> users) {
        this.users = (users == null) ? new ArrayList<>() : new ArrayList<>(users); // defensive copy for UI table
        fireTableDataChanged(); // refresh table after update
    }

    public User getUserAt(int row) {
        if (row < 0 || row >= users.size()) return null;
        return users.get(row);
    }

    @Override public int getRowCount() { return users.size(); }
    @Override public int getColumnCount() { return cols.length; }
    @Override public String getColumnName(int column) { return cols[column]; }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        User u = getUserAt(rowIndex);
        if (u == null) return "";
        return switch (columnIndex) {
            case 0 -> safe(u.getId());
            case 1 -> safe(u.getUsername());
            case 2 -> safe(u.getFullName());
            case 3 -> safe(u.getEmail());
            case 4 -> safe(u.getRoleDisplayName());
            case 5 -> u.isActive() ? "YES" : "NO"; // show boolean in a friendly way
            default -> "";
        };
    }

    private String safe(String v) { return v == null ? "" : v; }
}
