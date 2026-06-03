package com.mycompany.crsproject.ui.tablemodels;

import com.mycompany.crsproject.model.AuditLog;
import com.mycompany.crsproject.model.LoginLog;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class SimpleLogTableModel extends AbstractTableModel {

    public enum Mode { AUDIT, LOGIN }

    private Mode mode;

    private final String[] auditCols = {"Time", "Action", "Actor", "Role", "Target", "Details"};
    private final String[] loginCols = {"Username", "Login Time", "Login Binary", "Logout Time", "Logout Binary"};

    private List<AuditLog> auditLogs = new ArrayList<>();
    private List<LoginLog> loginLogs = new ArrayList<>();

    private SimpleLogTableModel(Mode mode) {
        this.mode = mode; // decides which set of columns/data this table exposes
    }

    public static SimpleLogTableModel forAudit() { return new SimpleLogTableModel(Mode.AUDIT); }
    public static SimpleLogTableModel forLogin() { return new SimpleLogTableModel(Mode.LOGIN); }

    public void setAuditLogs(List<AuditLog> logs) {
        this.mode = Mode.AUDIT; // switch table structure to audit mode
        this.auditLogs = (logs == null) ? new ArrayList<>() : new ArrayList<>(logs);
        fireTableStructureChanged(); // columns change between audit/login
    }

    public void setLoginLogs(List<LoginLog> logs) {
        this.mode = Mode.LOGIN; // switch table structure to login mode
        this.loginLogs = (logs == null) ? new ArrayList<>() : new ArrayList<>(logs);
        fireTableStructureChanged(); // columns change between audit/login
    }

    @Override public int getRowCount() {
        return mode == Mode.AUDIT ? auditLogs.size() : loginLogs.size(); // row source depends on mode
    }

    @Override public int getColumnCount() {
        return mode == Mode.AUDIT ? auditCols.length : loginCols.length; // column set depends on mode
    }

    @Override public String getColumnName(int column) {
        return mode == Mode.AUDIT ? auditCols[column] : loginCols[column];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        if (mode == Mode.AUDIT) {
            AuditLog l = auditLogs.get(rowIndex);
            if (l == null) return "";
            return switch (columnIndex) {
                case 0 -> l.getTimestamp() == null ? "" : l.getTimestamp().toString();
                case 1 -> l.getAction() == null ? "" : l.getAction().name();
                case 2 -> safe(l.getActorUsername());
                case 3 -> safe(l.getActorRole());
                case 4 -> safe(l.getTargetId());
                case 5 -> safe(l.getDetails());
                default -> "";
            };
        } else {
            LoginLog l = loginLogs.get(rowIndex);
            if (l == null) return "";
            return switch (columnIndex) {
                case 0 -> safe(l.getUsername());
                case 1 -> l.getLoginTime() == null ? "" : l.getLoginTime().toString();
                case 2 -> safe(l.getLoginTimeBinary());
                case 3 -> l.getLogoutTime() == null ? "" : l.getLogoutTime().toString();
                case 4 -> safe(l.getLogoutTimeBinary());
                default -> "";
            };
        }
    }

    private String safe(String v) { return v == null ? "" : v; }
}
