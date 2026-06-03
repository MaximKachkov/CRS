package com.mycompany.crsproject.ui.panels;

import com.mycompany.crsproject.model.AcademicPerformanceReport;
import com.mycompany.crsproject.model.Student;
import com.mycompany.crsproject.ui.AppContext;
import com.mycompany.crsproject.ui.UiDialogs;
import com.mycompany.crsproject.ui.UiValidators;
import com.mycompany.crsproject.ui.tablemodels.ReportLineTableModel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.nio.file.Path;
import java.util.List;

public class ReportPanel extends JPanel {

    private final AppContext ctx;

    private JComboBox<Student> cmbStudent;
    private JTextField txtYear;
    private JTextField txtSemester;
    private JLabel lblSemGpa;
    private JLabel lblCgpa;

    private ReportLineTableModel lineModel;
    private JTable table;

    private AcademicPerformanceReport currentReport;
    private JLabel lblStatus;

    public ReportPanel() {
        this(new AppContext());
    }

    public ReportPanel(AppContext ctx) {
        this.ctx = (ctx == null) ? new AppContext() : ctx; // defensive fallback
        buildUi();
        loadStudents(); // populate student dropdown
    }

    private void buildUi() {
        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(14, 14, 14, 14));

        JLabel title = new JLabel("Academic Performance Reports");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
        add(title, BorderLayout.NORTH);

        JPanel top = new JPanel(new BorderLayout(10, 10));
        top.add(buildForm(), BorderLayout.NORTH);
        top.add(buildSummary(), BorderLayout.SOUTH);

        add(top, BorderLayout.WEST);

        lineModel = new ReportLineTableModel();
        table = new JTable(lineModel);
        table.setRowHeight(26);
        table.setFillsViewportHeight(true);

        add(new JScrollPane(table), BorderLayout.CENTER);

        lblStatus = new JLabel("Ready");
        lblStatus.setBorder(new EmptyBorder(6, 0, 0, 0));
        add(lblStatus, BorderLayout.SOUTH);
    }

    private JComponent buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Generate"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cmbStudent = new JComboBox<>();
        txtYear = new JTextField("1", 6);
        txtSemester = new JTextField("1", 6);

        JButton btnGenerate = new JButton("Generate");
        JButton btnPdf = new JButton("Export PDF");
        JButton btnPdfEmail = new JButton("Export + Email");

        btnGenerate.addActionListener(e -> generate());       // build report in memory
        btnPdf.addActionListener(e -> exportPdf());           // export currentReport to PDF
        btnPdfEmail.addActionListener(e -> exportPdfEmail()); // export and send via email

        addRow(form, gbc, 0, "Student:", cmbStudent);
        addRow(form, gbc, 1, "Year:", txtYear);
        addRow(form, gbc, 2, "Semester:", txtSemester);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.add(btnGenerate);
        actions.add(btnPdf);
        actions.add(btnPdfEmail);

        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        form.add(new JLabel("Actions:"), gbc);
        gbc.gridx = 1; gbc.gridy = 3; gbc.weightx = 1;
        form.add(actions, gbc);

        return form;
    }

    private JComponent buildSummary() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createTitledBorder("Summary"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        lblSemGpa = new JLabel("-");
        lblCgpa = new JLabel("-");

        addRow(p, gbc, 0, "Semester GPA:", lblSemGpa);
        addRow(p, gbc, 1, "CGPA:", lblCgpa);

        return p;
    }

    private void loadStudents() {
        try {
            // service call may fail if role has no permission
            List<Student> students = ctx.students().getAllStudents();
            cmbStudent.removeAllItems();
            if (students != null) {
                for (Student s : students) cmbStudent.addItem(s);
            }
        } catch (Exception ex) {
            UiDialogs.error(this, "Failed to load students.\n" + ex.getMessage());
        }
    }

    private void generate() {
        Student s = (Student) cmbStudent.getSelectedItem();
        if (s == null) { UiDialogs.warn(this, "Select a student first."); return; }

        // validate term inputs before generating
        Integer year = UiValidators.requireInt(this, txtYear, "Year", 1);
        if (year == null) return;
        Integer sem = UiValidators.requireInt(this, txtSemester, "Semester", 1);
        if (sem == null) return;

        try {
            // generate report from service and display its lines in the table
            currentReport = ctx.reports().generateReport(s, year, sem);
            lineModel.setLines(currentReport.getLines());
            lblSemGpa.setText(String.format("%.2f", currentReport.getSemesterGpa()));
            lblCgpa.setText(String.format("%.2f", currentReport.getCumulativeGpa()));
            lblStatus.setText("Report generated.");
        } catch (Exception ex) {
            UiDialogs.error(this, "Failed to generate report.\n" + ex.getMessage());
        }
    }

    private void exportPdf() {
        if (currentReport == null) {
            UiDialogs.warn(this, "Generate a report first.");
            return;
        }
        try {
            // export to PDF and store export log in repository
            Path p = ctx.reports().exportToPdfAndLog(currentReport);
            UiDialogs.info(this, "PDF exported:\n" + p.toAbsolutePath());
        } catch (Exception ex) {
            UiDialogs.error(this, "PDF export failed.\n" + ex.getMessage());
        }
    }

    private void exportPdfEmail() {
        Student s = (Student) cmbStudent.getSelectedItem();
        if (s == null) { UiDialogs.warn(this, "Select a student."); return; }

        Integer year = UiValidators.requireInt(this, txtYear, "Year", 1);
        if (year == null) return;
        Integer sem = UiValidators.requireInt(this, txtSemester, "Semester", 1);
        if (sem == null) return;

        JTextField txtEmail = new JTextField(22);
        int r = JOptionPane.showConfirmDialog(this, txtEmail, "Recipient Email", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r != JOptionPane.OK_OPTION) return; // cancel

        String email = txtEmail.getText() == null ? "" : txtEmail.getText().trim();
        if (email.isEmpty()) {
            UiDialogs.warn(this, "Email cannot be empty.");
            return;
        }

        try {
            // generates + exports + emails in one service call
            Path p = ctx.reports().exportToPdfAndEmail(s, year, sem, email);
            UiDialogs.info(this, "PDF exported and email sent.\nPath:\n" + p.toAbsolutePath());
        } catch (Exception ex) {
            UiDialogs.error(this, "Export/email failed.\n" + ex.getMessage());
        }
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, Component field) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1; gbc.gridy = row; gbc.weightx = 1;
        panel.add(field, gbc);
    }
}
