package com.mycompany.crsproject.ui.panels;

import com.mycompany.crsproject.model.AuditLog;
import com.mycompany.crsproject.model.LoginLog;
import com.mycompany.crsproject.ui.AppContext;
import com.mycompany.crsproject.ui.UiDialogs;
import com.mycompany.crsproject.ui.tablemodels.SimpleLogTableModel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class LogsPanel extends JPanel {

    private final AppContext ctx;

    private SimpleLogTableModel auditModel;
    private SimpleLogTableModel loginModel;

    private JLabel lblStatus;

    public LogsPanel() {
        this(new AppContext());
    }

    public LogsPanel(AppContext ctx) {
        this.ctx = (ctx == null) ? new AppContext() : ctx; // ensure panel always has a context
        buildUi();
        refresh(); // load logs on open
    }

    private void buildUi() {
        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(14, 14, 14, 14));

        JPanel top = new JPanel(new BorderLayout(10, 10));
        JLabel title = new JLabel("Logs");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));

        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(e -> refresh()); // reload both tables

        top.add(title, BorderLayout.WEST);
        top.add(btnRefresh, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();

        auditModel = SimpleLogTableModel.forAudit();
        JTable tblAudit = new JTable(auditModel);
        tblAudit.setRowHeight(26);
        tblAudit.setFillsViewportHeight(true);

        loginModel = SimpleLogTableModel.forLogin();
        JTable tblLogin = new JTable(loginModel);
        tblLogin.setRowHeight(26);
        tblLogin.setFillsViewportHeight(true);

        tabs.addTab("Audit Logs", new JScrollPane(tblAudit));
        tabs.addTab("Login Logs", new JScrollPane(tblLogin));

        add(tabs, BorderLayout.CENTER);

        lblStatus = new JLabel("Ready");
        lblStatus.setBorder(new EmptyBorder(6, 0, 0, 0));
        add(lblStatus, BorderLayout.SOUTH);
    }

    public final void refresh() {
        try {
            // both calls may be role-restricted (System Admin only)
            List<AuditLog> audits = ctx.auditLogs().getAllLogs();
            auditModel.setAuditLogs(audits);

            List<LoginLog> logins = ctx.loginLogs().getAllLogs();
            loginModel.setLoginLogs(logins);

            lblStatus.setText("Loaded audit=" + (audits == null ? 0 : audits.size())
                    + " | login=" + (logins == null ? 0 : logins.size()));
        } catch (Exception ex) {
            lblStatus.setText("Error / access denied.");
            UiDialogs.error(this, "Unable to load logs.\n" + ex.getMessage());
        }
    }
}
