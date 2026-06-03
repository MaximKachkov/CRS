package com.mycompany.crsproject.ui.panels;

import com.mycompany.crsproject.model.*;
import com.mycompany.crsproject.service.ServiceException;
import com.mycompany.crsproject.ui.AppContext;
import com.mycompany.crsproject.ui.UiDialogs;
import com.mycompany.crsproject.ui.UiValidators;
import com.mycompany.crsproject.ui.tablemodels.UserTableModel;
import com.mycompany.crsproject.util.IdGeneratorUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.List;

public class UsersPanel extends JPanel {

    private final AppContext ctx;

    private UserTableModel model;
    private JTable table;
    private JTextField txtSearch;
    private JLabel lblStatus;

    public UsersPanel() {
        this(new AppContext());
    }

    public UsersPanel(AppContext ctx) {
        this.ctx = (ctx == null) ? new AppContext() : ctx; // panel should never have null context
        buildUi();
        refresh(); // initial load
    }

    private void buildUi() {
        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(14, 14, 14, 14));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);
    }

    private JComponent buildHeader() {
        JPanel p = new JPanel(new BorderLayout(10, 10));

        JLabel title = new JLabel("Users Management");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        txtSearch = new JTextField(22);
        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(e -> refresh()); // reload users list

        right.add(new JLabel("Search:"));
        right.add(txtSearch);
        right.add(btnRefresh);

        p.add(title, BorderLayout.WEST);
        p.add(right, BorderLayout.EAST);

        return p;
    }

    private JComponent buildCenter() {
        model = new UserTableModel();
        table = new JTable(model);
        table.setRowHeight(26);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        TableRowSorter<UserTableModel> sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        // live search filter (case-insensitive regex)
        txtSearch.getDocument().addDocumentListener((SimpleDocumentListener) e -> {
            String q = txtSearch.getText() == null ? "" : txtSearch.getText().trim();
            if (q.isEmpty()) sorter.setRowFilter(null);
            else sorter.setRowFilter(RowFilter.regexFilter("(?i)" + q));
        });

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton btnAdd = new JButton("Add User");
        JButton btnEdit = new JButton("Edit");
        JButton btnDeactivate = new JButton("Deactivate");
        JButton btnResetPw = new JButton("Reset Password");

        btnAdd.addActionListener(e -> addUser());          // open create user dialog
        btnEdit.addActionListener(e -> editUser());        // open edit dialog
        btnDeactivate.addActionListener(e -> deactivateUser()); // deactivate selected user
        btnResetPw.addActionListener(e -> resetPassword());     // reset password flow

        actions.add(btnAdd);
        actions.add(btnEdit);
        actions.add(btnDeactivate);
        actions.add(btnResetPw);

        JPanel center = new JPanel(new BorderLayout(10, 10));
        center.add(actions, BorderLayout.NORTH);
        center.add(new JScrollPane(table), BorderLayout.CENTER);
        return center;
    }

    private JComponent buildFooter() {
        JPanel p = new JPanel(new BorderLayout());
        lblStatus = new JLabel("Ready");
        lblStatus.setBorder(new EmptyBorder(6, 0, 0, 0));
        p.add(lblStatus, BorderLayout.WEST);
        return p;
    }

    public final void refresh() {
        try {
            // service may deny access if not System Admin
            List<User> users = ctx.users().getAllUsers();
            model.setUsers(users);
            lblStatus.setText("Loaded " + (users == null ? 0 : users.size()) + " users.");
        } catch (Exception ex) {
            model.setUsers(List.of());
            lblStatus.setText("Access denied or error.");
            UiDialogs.error(this, "Unable to load users.\n" + ex.getMessage());
        }
    }

    private User getSelectedUser() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) return null;
        int modelRow = table.convertRowIndexToModel(viewRow); // convert due to filtering/sorting
        return model.getUserAt(modelRow);
    }

    private void addUser() {
        JTextField txtUsername = new JTextField(18);
        JTextField txtFullName = new JTextField(18);
        JTextField txtEmail = new JTextField(18);
        JPasswordField pf = new JPasswordField(18);

        JComboBox<String> cmbRole = new JComboBox<>(new String[]{
                "SYSTEM_ADMIN", "COURSE_ADMIN", "ACADEMIC_OFFICER", "INSTRUCTOR"
        });

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addRow(form, gbc, 0, "Role Code:", cmbRole);
        addRow(form, gbc, 1, "Username:", txtUsername);
        addRow(form, gbc, 2, "Full Name:", txtFullName);
        addRow(form, gbc, 3, "Email (optional):", txtEmail);
        addRow(form, gbc, 4, "Password:", pf);

        int r = JOptionPane.showConfirmDialog(this, form, "Add User", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r != JOptionPane.OK_OPTION) return; // cancel

        // validate all user inputs before creating entity
        String username = UiValidators.requireText(this, txtUsername, "Username");
        if (username == null) return;
        String fullName = UiValidators.requireText(this, txtFullName, "Full name");
        if (fullName == null) return;
        String email = UiValidators.optionalValidEmailOrBlank(this, txtEmail, "email");
        if (email == null) return;
        String pw = UiValidators.passwordFrom(this, pf, "Password", 4);
        if (pw == null) return;

        String roleCode = (String) cmbRole.getSelectedItem();
        String id = IdGeneratorUtil.nextUserId();

        // create correct concrete subclass based on role
        User u = createUserByRole(roleCode, id, username, fullName, email);

        try {
            ctx.users().createUser(u, pw); // service hashes password and persists user
            UiDialogs.info(this, "User created: " + u.getUsername());
            refresh();
        } catch (ServiceException ex) {
            UiDialogs.error(this, ex.getMessage());
        } catch (Exception ex) {
            UiDialogs.error(this, "Failed to create user.", ex);
        }
    }

    private void editUser() {
        User selected = getSelectedUser();
        if (selected == null) {
            UiDialogs.warn(this, "Please select a user first.");
            return;
        }

        JTextField txtUsername = new JTextField(selected.getUsername(), 18);
        JTextField txtFullName = new JTextField(selected.getFullName(), 18);
        JTextField txtEmail = new JTextField(selected.getEmail(), 18);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addRow(form, gbc, 0, "User ID:", new JLabel(selected.getId()));
        addRow(form, gbc, 1, "Role:", new JLabel(selected.getRoleDisplayName()));
        addRow(form, gbc, 2, "Username:", txtUsername);
        addRow(form, gbc, 3, "Full Name:", txtFullName);
        addRow(form, gbc, 4, "Email:", txtEmail);

        int r = JOptionPane.showConfirmDialog(this, form, "Edit User", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r != JOptionPane.OK_OPTION) return; // cancel

        String username = UiValidators.requireText(this, txtUsername, "Username");
        if (username == null) return;
        String fullName = UiValidators.requireText(this, txtFullName, "Full name");
        if (fullName == null) return;
        String email = UiValidators.optionalValidEmailOrBlank(this, txtEmail, "email");
        if (email == null) return;

        try {
            // keep same concrete type
            User updated = createUserByRole(selected.getRoleCode(),
                    selected.getId(),
                    username,
                    fullName,
                    email);

            boolean ok = ctx.users().updateUser(updated);
            if (ok) UiDialogs.info(this, "User updated.");
            else UiDialogs.warn(this, "Update failed.");
            refresh();
        } catch (Exception ex) {
            UiDialogs.error(this, "Failed to update user.", ex);
        }
    }

    private void deactivateUser() {
        User selected = getSelectedUser();
        if (selected == null) {
            UiDialogs.warn(this, "Please select a user first.");
            return;
        }
        if (!UiDialogs.confirm(this, "Deactivate user " + selected.getUsername() + "?")) return; // confirm destructive action

        try {
            boolean ok = ctx.users().deactivateUser(selected.getId());
            if (ok) UiDialogs.info(this, "User deactivated.");
            else UiDialogs.warn(this, "Deactivate failed.");
            refresh();
        } catch (Exception ex) {
            UiDialogs.error(this, "Failed to deactivate user.", ex);
        }
    }

    private void resetPassword() {
        User selected = getSelectedUser();
        if (selected == null) {
            UiDialogs.warn(this, "Please select a user first.");
            return;
        }

        JPasswordField pf = new JPasswordField(18);
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(new EmptyBorder(10, 10, 10, 10));
        p.add(new JLabel("New password for: " + selected.getUsername()), BorderLayout.NORTH);
        p.add(pf, BorderLayout.CENTER);

        int r = JOptionPane.showConfirmDialog(this, p, "Reset Password", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r != JOptionPane.OK_OPTION) return; // cancel

        String pw = UiValidators.passwordFrom(this, pf, "New password", 4);
        if (pw == null) return;

        try {
            // service hashes and persists updated password
            boolean ok = ctx.users().resetPassword(selected.getId(), pw);
            if (ok) UiDialogs.info(this, "Password reset successful.");
            else UiDialogs.warn(this, "Password reset failed.");
        } catch (Exception ex) {
            UiDialogs.error(this, "Failed to reset password.", ex);
        }
    }

    private User createUserByRole(String roleCode, String id, String username, String fullName, String email) {
        boolean active = true;
        String placeholderHash = "temp"; // will be overwritten by UserService.createUser()
        return switch (roleCode) {
            case "SYSTEM_ADMIN" -> new SystemAdmin(id, username, placeholderHash, fullName, email, active);
            case "COURSE_ADMIN" -> new CourseAdministrator(id, username, placeholderHash, fullName, email, active);
            case "ACADEMIC_OFFICER" -> new AcademicOfficer(id, username, placeholderHash, fullName, email, active);
            default -> new Instructor(id, username, placeholderHash, fullName, email, active);
        };
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, Component field) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1; gbc.gridy = row; gbc.weightx = 1;
        panel.add(field, gbc);
    }

    @FunctionalInterface
    private interface SimpleDocumentListener extends javax.swing.event.DocumentListener {
        void update(javax.swing.event.DocumentEvent e);
        @Override default void insertUpdate(javax.swing.event.DocumentEvent e) { update(e); }
        @Override default void removeUpdate(javax.swing.event.DocumentEvent e) { update(e); }
        @Override default void changedUpdate(javax.swing.event.DocumentEvent e) { update(e); }
    }
}
