package com.mycompany.crsproject.ui;

import com.mycompany.crsproject.model.User;
import com.mycompany.crsproject.service.AuthService;
import com.mycompany.crsproject.service.AuthorizationService;
import com.mycompany.crsproject.service.SessionContext;
import com.mycompany.crsproject.ui.panels.*;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private final AuthService authService;
    private final User user;

    private JLabel lblUser;
    private JTabbedPane tabs;

    public MainFrame(AuthService authService, User user) {
        super("CRS - Main");
        this.authService = authService;
        this.user = user;

        if (this.user == null) {
            throw new IllegalStateException("No logged-in user found."); // main screen requires a valid session
        }

        buildUi();
        loadTabsByRole(); // show only allowed tabs for this role

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 650);
        setLocationRelativeTo(null);
        setResizable(true);
    }

    private void buildUi() {
        JPanel root = new JPanel(new BorderLayout());

        JPanel top = new JPanel(new BorderLayout(10, 10));
        top.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel title = new JLabel("Course Recovery System");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));

        lblUser = new JLabel(
                "Logged in: " + user.getFullName() + " (" + user.getRoleDisplayName() + ")"
        ); // show current session identity

        JButton btnLogout = new JButton("Logout");
        btnLogout.addActionListener(e -> doLogout()); // end session + return to login screen

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.add(lblUser);
        right.add(btnLogout);

        top.add(title, BorderLayout.WEST);
        top.add(right, BorderLayout.EAST);

        root.add(top, BorderLayout.NORTH);

        tabs = new JTabbedPane();
        root.add(tabs, BorderLayout.CENTER);

        root.add(new JLabel("Ready", SwingConstants.LEFT), BorderLayout.SOUTH); // simple status footer

        setContentPane(root);
    }

    private void loadTabsByRole() {
        String role = user.getRoleCode(); // permission logic uses role code

        tabs.addTab("Home", new HomePanel()); // home is always available

        if (AuthorizationService.SYSTEM_ADMIN.equals(role)) {
            // system admin: full oversight tabs
            tabs.addTab("Reports", new ReportPanel());
            tabs.addTab("Students", new StudentsPanel());
            tabs.addTab("Users", new UsersPanel());
            tabs.addTab("Logs", new LogsPanel());
            return;
        }

        if (AuthorizationService.COURSE_ADMIN.equals(role)) {
            // course admin: manage courses + students + enrollments + reports + plans
            tabs.addTab("Courses", new CoursesPanel());
            tabs.addTab("Students", new StudentsPanel());
            tabs.addTab("Eligibility/Enrollment", new EligibilityEnrollmentPanel());
            tabs.addTab("Reports", new ReportPanel());
            tabs.addTab("Recovery Plans", new RecoveryPlanPanel());
            return;
        }

        if (AuthorizationService.INSTRUCTOR.equals(role)) {
            // instructor: work mainly with plans and students
            tabs.addTab("Recovery Plans", new RecoveryPlanPanel());
            tabs.addTab("Students", new StudentsPanel());
            return;
        }

        if (AuthorizationService.ACADEMIC_OFFICER.equals(role)) {
            // academic officer: monitor students + eligibility + reports + plans
            tabs.addTab("Students", new StudentsPanel());
            tabs.addTab("Eligibility/Enrollment", new EligibilityEnrollmentPanel());
            tabs.addTab("Reports", new ReportPanel());
            tabs.addTab("Recovery Plans", new RecoveryPlanPanel());
        }
    }

    private void doLogout() {
        if (JOptionPane.showConfirmDialog(this, "Logout now?",
                "Confirm Logout", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;

        // cleanly end session and return user to login UI
        authService.logout(SessionContext.getCurrentUser());
        SessionContext.clear();
        new LoginFrame().setVisible(true);
        dispose();
    }
}
