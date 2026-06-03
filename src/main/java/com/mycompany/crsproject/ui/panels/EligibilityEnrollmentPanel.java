package com.mycompany.crsproject.ui.panels;

import com.mycompany.crsproject.model.Enrollment;
import com.mycompany.crsproject.model.Student;
import com.mycompany.crsproject.service.EligibilityService;
import com.mycompany.crsproject.ui.AppContext;
import com.mycompany.crsproject.ui.UiDialogs;
import com.mycompany.crsproject.ui.UiValidators;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class EligibilityEnrollmentPanel extends JPanel {

    private final AppContext ctx;
    private final EligibilityService eligibilityService = new EligibilityService(); // pure calculation helper

    private JComboBox<Student> cmbStudent;
    private JTextField txtYearOfStudy;
    private JTextField txtSemester;
    private JLabel lblCgpa;
    private JLabel lblFailed;
    private JLabel lblEligible;
    private JLabel lblStatus;

    public EligibilityEnrollmentPanel() {
        this(new AppContext());
    }

    public EligibilityEnrollmentPanel(AppContext ctx) {
        this.ctx = (ctx == null) ? new AppContext() : ctx; // keep panel safe if caller passes null
        buildUi();
        loadStudents(); // initial dropdown fill
    }

    private void buildUi() {
        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(14, 14, 14, 14));

        JLabel title = new JLabel("Eligibility Check & Enrollment");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
        add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cmbStudent = new JComboBox<>();
        txtYearOfStudy = new JTextField("1", 6);
        txtSemester = new JTextField("1", 6);

        JButton btnCheck = new JButton("Check Eligibility");
        JButton btnRegister = new JButton("Register If Eligible");

        lblCgpa = new JLabel("-");
        lblFailed = new JLabel("-");
        lblEligible = new JLabel("-");

        int r = 0;
        addRow(form, gbc, r++, "Student:", cmbStudent);
        addRow(form, gbc, r++, "Year of Study:", txtYearOfStudy);
        addRow(form, gbc, r++, "Semester:", txtSemester);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.add(btnCheck);
        buttons.add(btnRegister);

        gbc.gridx = 0; gbc.gridy = r; gbc.weightx = 0;
        form.add(new JLabel("Actions:"), gbc);
        gbc.gridx = 1; gbc.gridy = r++; gbc.weightx = 1;
        form.add(buttons, gbc);

        addRow(form, gbc, r++, "CGPA:", lblCgpa);
        addRow(form, gbc, r++, "Failed Courses:", lblFailed);
        addRow(form, gbc, r++, "Eligible:", lblEligible);

        add(form, BorderLayout.CENTER);

        lblStatus = new JLabel("Ready");
        lblStatus.setBorder(new EmptyBorder(6, 0, 0, 0));
        add(lblStatus, BorderLayout.SOUTH);

        // hook actions last so UI is fully ready
        btnCheck.addActionListener(e -> doCheck());
        btnRegister.addActionListener(e -> doRegister());
    }

    private void loadStudents() {
        try {
            // student list depends on current logged-in role (service may deny)
            List<Student> students = ctx.students().getAllStudents();
            cmbStudent.removeAllItems();
            if (students != null) {
                for (Student s : students) cmbStudent.addItem(s);
            }
            lblStatus.setText("Loaded students: " + (students == null ? 0 : students.size()));
        } catch (Exception ex) {
            UiDialogs.error(this, "Failed to load students.\n" + ex.getMessage());
        }
    }

    private void doCheck() {
        Student s = (Student) cmbStudent.getSelectedItem();
        if (s == null) {
            UiDialogs.warn(this, "Select a student first.");
            return;
        }

        // local calculations (no persistence)
        double cgpa = eligibilityService.calculateCGPA(s);
        int failed = eligibilityService.countFailedCourses(s);
        boolean eligible = eligibilityService.isEligibleToProgress(s);

        lblCgpa.setText(String.format("%.2f", cgpa));
        lblFailed.setText(String.valueOf(failed));
        lblEligible.setText(eligible ? "YES" : "NO");
        lblStatus.setText("Eligibility checked.");
    }

    private void doRegister() {
        Student s = (Student) cmbStudent.getSelectedItem();
        if (s == null) {
            UiDialogs.warn(this, "Select a student first.");
            return;
        }

        // validate term inputs before calling enrollment service
        Integer year = UiValidators.requireInt(this, txtYearOfStudy, "Year of study", 1);
        if (year == null) return;
        Integer sem = UiValidators.requireInt(this, txtSemester, "Semester", 1);
        if (sem == null) return;

        try {
            // service will re-check eligibility and create enrollment if allowed
            Enrollment en = ctx.enrollment().registerIfEligible(s, year, sem);
            UiDialogs.info(this, "Registered successfully.\nEnrollment ID: " + en.getEnrollmentId());
            lblStatus.setText("Enrollment created: " + en.getEnrollmentId());
        } catch (Exception ex) {
            UiDialogs.error(this, "Registration failed.\n" + ex.getMessage());
        }
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, Component field) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1; gbc.gridy = row; gbc.weightx = 1;
        panel.add(field, gbc);
    }
}
