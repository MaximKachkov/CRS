package com.mycompany.crsproject.ui.panels;

import com.mycompany.crsproject.model.Student;
import com.mycompany.crsproject.service.AuthorizationService;
import com.mycompany.crsproject.service.SessionContext;
import com.mycompany.crsproject.ui.AppContext;
import com.mycompany.crsproject.ui.UiDialogs;
import com.mycompany.crsproject.ui.UiValidators;
import com.mycompany.crsproject.ui.tablemodels.StudentTableModel;
import com.mycompany.crsproject.util.IdGeneratorUtil;
import com.mycompany.crsproject.ui.util.SimpleDocumentListener;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.List;

public class StudentsPanel extends JPanel {

    private final AppContext ctx;

    private StudentTableModel model;
    private JTable table;
    private JTextField txtSearch;
    private JLabel lblStatus;
    private final boolean canManage;

    public StudentsPanel() {
        this(new AppContext());
    }

    public StudentsPanel(AppContext ctx) {
        this.ctx = (ctx == null) ? new AppContext() : ctx;

        // compute permissions once at panel creation (based on current session user)
        AuthorizationService authz = new AuthorizationService();
        canManage = authz.canStudentManagement(SessionContext.getCurrentUser());

        buildUi();
        refresh(); // initial data load
    }

    private void buildUi() {
        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(14, 14, 14, 14));

        JPanel top = new JPanel(new BorderLayout(10, 10));
        JLabel title = new JLabel("Students");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        txtSearch = new JTextField(22);
        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(e -> refresh()); // manual reload
        right.add(new JLabel("Search:"));
        right.add(txtSearch);
        right.add(btnRefresh);

        top.add(title, BorderLayout.WEST);
        top.add(right, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        model = new StudentTableModel(ctx);
        table = new JTable(model);
        table.setRowHeight(26);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        TableRowSorter<StudentTableModel> sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        // live search filter (case-insensitive regex)
        txtSearch.getDocument().addDocumentListener((SimpleDocumentListener) e -> {
            String q = txtSearch.getText() == null ? "" : txtSearch.getText().trim();
            if (q.isEmpty()) sorter.setRowFilter(null);
            else sorter.setRowFilter(RowFilter.regexFilter("(?i)" + q));
        });

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton btnAdd = new JButton("Add Student");
        JButton btnEdit = new JButton("Edit");
        actions.add(btnAdd);
        actions.add(btnEdit);

        // lock buttons if user only has read access
        btnAdd.setEnabled(canManage);
        btnEdit.setEnabled(canManage);

        btnAdd.addActionListener(e -> {
            if (!canManage) {
                UiDialogs.warn(this, "Read-only access. You cannot add students.");
                return;
            }
            addStudent();
        });

        btnEdit.addActionListener(e -> {
            if (!canManage) {
                UiDialogs.warn(this, "Read-only access. You cannot edit students.");
                return;
            }
            editStudent();
        });

        JPanel center = new JPanel(new BorderLayout(10, 10));
        center.add(actions, BorderLayout.NORTH);
        center.add(new JScrollPane(table), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        lblStatus = new JLabel("Ready");
        lblStatus.setBorder(new EmptyBorder(6, 0, 0, 0));
        add(lblStatus, BorderLayout.SOUTH);
    }

    public final void refresh() {
        try {
            // service enforces role permissions (may throw)
            List<Student> students = ctx.students().getAllStudents();
            model.setStudents(students);
            lblStatus.setText("Loaded " + (students == null ? 0 : students.size()) + " students.");
        } catch (Exception ex) {
            model.setStudents(List.of());
            lblStatus.setText("Error / access denied.");
            UiDialogs.error(this, "Unable to load students.\n" + ex.getMessage());
        }
    }

    private Student selectedStudent() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) return null;
        return model.getStudentAt(table.convertRowIndexToModel(viewRow)); // convert due to sorting/filtering
    }

    private void addStudent() {
        JTextField txtName = new JTextField(18);
        JTextField txtProgram = new JTextField(18);
        JTextField txtYear = new JTextField("1", 6);
        JTextField txtSemester = new JTextField("1", 6);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addRow(form, gbc, 0, "Name:", txtName);
        addRow(form, gbc, 1, "Program:", txtProgram);
        addRow(form, gbc, 2, "Year:", txtYear);
        addRow(form, gbc, 3, "Semester:", txtSemester);

        int r = JOptionPane.showConfirmDialog(this, form, "Add Student", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r != JOptionPane.OK_OPTION) return; // cancel

        // validate required inputs before building model object
        String name = UiValidators.requireText(this, txtName, "Name");
        if (name == null) return;
        String program = UiValidators.requireText(this, txtProgram, "Program");
        if (program == null) return;

        Integer year = UiValidators.requireInt(this, txtYear, "Year", 1);
        if (year == null) return;
        Integer sem = UiValidators.requireInt(this, txtSemester, "Semester", 1);
        if (sem == null) return;

        // generate ID on the client side (repo/service will persist)
        String id = IdGeneratorUtil.nextStudentId();
        Student s = new Student(id, name, program, year, sem);

        try {
            ctx.students().addStudent(s);
            UiDialogs.info(this, "Student created: " + s.getStudentId());
            refresh();
        } catch (Exception ex) {
            UiDialogs.error(this, "Failed to add student.", ex);
        }
    }

    private void editStudent() {
        Student s = selectedStudent();
        if (s == null) {
            UiDialogs.warn(this, "Select a student first.");
            return;
        }

        JTextField txtName = new JTextField(s.getName(), 18);
        JTextField txtProgram = new JTextField(s.getProgram(), 18);
        JTextField txtYear = new JTextField(String.valueOf(s.getYear()), 6);
        JTextField txtSemester = new JTextField(String.valueOf(s.getSemester()), 6);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addRow(form, gbc, 0, "Student ID:", new JLabel(s.getStudentId())); // ID stays unchanged
        addRow(form, gbc, 1, "Name:", txtName);
        addRow(form, gbc, 2, "Program:", txtProgram);
        addRow(form, gbc, 3, "Year:", txtYear);
        addRow(form, gbc, 4, "Semester:", txtSemester);

        int r = JOptionPane.showConfirmDialog(this, form, "Edit Student", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r != JOptionPane.OK_OPTION) return; // cancel

        String name = UiValidators.requireText(this, txtName, "Name");
        if (name == null) return;
        String program = UiValidators.requireText(this, txtProgram, "Program");
        if (program == null) return;

        Integer year = UiValidators.requireInt(this, txtYear, "Year", 1);
        if (year == null) return;
        Integer sem = UiValidators.requireInt(this, txtSemester, "Semester", 1);
        if (sem == null) return;

        try {
            // preserve important existing fields (grades, eligibility flag)
            Student updated = new Student(s.getStudentId(), name, program, year, sem);
            updated.setGrades(s.getGrades());
            updated.setEligibleNextLevel(s.isEligibleNextLevel());

            boolean ok = ctx.students().updateStudent(updated);
            if (ok) UiDialogs.info(this, "Student updated.");
            else UiDialogs.warn(this, "Update failed.");
            refresh();
        } catch (Exception ex) {
            UiDialogs.error(this, "Failed to update student.", ex);
        }
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, Component field) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1; gbc.gridy = row; gbc.weightx = 1;
        panel.add(field, gbc);
    }
}
