package com.mycompany.crsproject.ui.panels;

import com.mycompany.crsproject.model.RecoveryPlan;
import com.mycompany.crsproject.model.User;
import com.mycompany.crsproject.service.SessionContext;
import com.mycompany.crsproject.ui.AppContext;
import com.mycompany.crsproject.ui.UiDialogs;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class HomePanel extends JPanel {

    private final AppContext ctx;

    private JLabel lblWelcome;
    private JLabel lblRole;
    private JLabel lblCourses;
    private JLabel lblStudents;
    private JLabel lblPlans;
    private JLabel lblHint;

    public HomePanel() {
        this(new AppContext());
    }

    public HomePanel(AppContext ctx) {
        this.ctx = (ctx == null) ? new AppContext() : ctx; // avoid null context crashes
        buildUi();
        refresh(); // populate dashboard counts
    }

    private void buildUi() {
        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(14, 14, 14, 14));

        // Header
        JPanel header = new JPanel(new BorderLayout(10, 10));
        header.setBorder(new EmptyBorder(8, 10, 8, 10));

        lblWelcome = new JLabel("Welcome");
        lblWelcome.setFont(lblWelcome.getFont().deriveFont(Font.BOLD, 20f));

        lblRole = new JLabel("");
        lblRole.setHorizontalAlignment(SwingConstants.RIGHT);

        header.add(lblWelcome, BorderLayout.WEST);
        header.add(lblRole, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        // Center cards
        JPanel cards = new JPanel(new GridLayout(1, 3, 12, 12));

        lblCourses = makeCard("Courses", "0");
        lblStudents = makeCard("Students", "0");
        lblPlans = makeCard("Recovery Plans", "0");

        cards.add(wrapCard(lblCourses));
        cards.add(wrapCard(lblStudents));
        cards.add(wrapCard(lblPlans));

        add(cards, BorderLayout.CENTER);

        // Footer
        JPanel footer = new JPanel(new BorderLayout(10, 10));
        footer.setBorder(new EmptyBorder(8, 10, 8, 10));

        lblHint = new JLabel("Tip: Use tabs above to manage users, students, courses, recovery plans and reports.");

        JButton btnRefresh = new JButton("Refresh Dashboard");
        btnRefresh.addActionListener(e -> refresh()); // re-fetch counts on demand

        footer.add(lblHint, BorderLayout.CENTER);
        footer.add(btnRefresh, BorderLayout.EAST);

        add(footer, BorderLayout.SOUTH);
    }

    private JLabel makeCard(String title, String value) {
        JLabel lbl = new JLabel("<html><div style='font-size:12px; opacity:0.85;'>" + title
                + "</div><div style='font-size:28px; font-weight:700; margin-top:6px;'>" + value + "</div></html>");
        lbl.setBorder(new EmptyBorder(16, 16, 16, 16));
        return lbl;
    }

    private JPanel wrapCard(JLabel lbl) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIManager.getColor("Separator.foreground")),
                new EmptyBorder(6, 6, 6, 6)
        ));
        p.add(lbl, BorderLayout.CENTER);
        return p;
    }

    public final void refresh() {
        try {
            // pull current user from session for greeting + role display
            User u = SessionContext.getCurrentUser();
            String name = (u == null) ? "Guest" : u.getFullName();
            String role = (u == null) ? "" : u.getRoleDisplayName();

            lblWelcome.setText("Welcome, " + name);
            lblRole.setText(role.isBlank() ? "" : ("Role: " + role));

            // each call might be access-restricted, so we isolate them safely
            int courseCount = safeSize(() -> ctx.courses().getAllCourses());
            int studentCount = safeSize(() -> ctx.students().getAllStudents());
            int planCount = safeSize(() -> ctx.recovery().getAllPlans());

            lblCourses.setText(cardHtml("Courses", courseCount));
            lblStudents.setText(cardHtml("Students", studentCount));
            lblPlans.setText(cardHtml("Recovery Plans", planCount));

            lblHint.setText("Ready.");
        } catch (Exception ex) {
            // dashboard should still render even if role can't access some services
            lblHint.setText("Some data not accessible for your role.");
        }
    }

    private int safeSize(SupplierList supplier) {
        try {
            List<?> list = supplier.get();
            return list == null ? 0 : list.size();
        } catch (Exception ignored) {
            return 0; // hide access errors and just show 0
        }
    }

    private String cardHtml(String title, int value) {
        return "<html><div style='font-size:12px; opacity:0.85;'>" + title
                + "</div><div style='font-size:28px; font-weight:700; margin-top:6px;'>" + value + "</div></html>";
    }

    @FunctionalInterface
    private interface SupplierList {
        List<?> get();
    }
}
