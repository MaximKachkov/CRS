package com.mycompany.crsproject.ui.panels;

import com.mycompany.crsproject.model.Course;
import com.mycompany.crsproject.model.CourseComponent;
import com.mycompany.crsproject.ui.AppContext;
import com.mycompany.crsproject.ui.UiDialogs;
import com.mycompany.crsproject.ui.UiValidators;
import com.mycompany.crsproject.ui.tablemodels.CourseTableModel;
import com.mycompany.crsproject.ui.util.SimpleDocumentListener;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class CoursesPanel extends JPanel {

    private final AppContext ctx;

    private CourseTableModel model;
    private JTable table;
    private JTextField txtSearch;
    private JLabel lblStatus;

    public CoursesPanel() {
        this(new AppContext());
    }

    public CoursesPanel(AppContext ctx) {
        this.ctx = (ctx == null) ? new AppContext() : ctx; // fallback context so panel never breaks
        buildUi();
        refresh(); // load initial data right away
    }

    private void buildUi() {
        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(14, 14, 14, 14));

        JPanel top = new JPanel(new BorderLayout(10, 10));
        JLabel title = new JLabel("Courses");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        txtSearch = new JTextField(22);
        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(e -> refresh()); // manual reload button
        right.add(new JLabel("Search:"));
        right.add(txtSearch);
        right.add(btnRefresh);

        top.add(title, BorderLayout.WEST);
        top.add(right, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        model = new CourseTableModel();
        table = new JTable(model);
        table.setRowHeight(26);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); // keep selection logic simple

        TableRowSorter<CourseTableModel> sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        // live search filter (case-insensitive regex)
        txtSearch.getDocument().addDocumentListener((SimpleDocumentListener) e -> {
            String q = txtSearch.getText() == null ? "" : txtSearch.getText().trim();
            if (q.isEmpty()) sorter.setRowFilter(null);
            else sorter.setRowFilter(RowFilter.regexFilter("(?i)" + q));
        });

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton btnAdd = new JButton("Add Course");
        JButton btnEdit = new JButton("Edit Course");
        actions.add(btnAdd);
        actions.add(btnEdit);

        btnAdd.addActionListener(e -> addCourse());   // open add dialog
        btnEdit.addActionListener(e -> editCourse()); // open edit dialog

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
            // pulls from service layer (may throw if role has no access)
            List<Course> courses = ctx.courses().getAllCourses();
            model.setCourses(courses);
            lblStatus.setText("Loaded " + (courses == null ? 0 : courses.size()) + " courses.");
        } catch (Exception ex) {
            // keep UI stable even if access denied / error happens
            model.setCourses(List.of());
            lblStatus.setText("Error / access denied.");
            UiDialogs.error(this, "Unable to load courses.\n" + ex.getMessage());
        }
    }

    private Course selectedCourse() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) return null;
        return model.getCourseAt(table.convertRowIndexToModel(viewRow)); // convert due to sorting/filtering
    }

    private void addCourse() {
        JTextField txtCode = new JTextField(12);
        JTextField txtTitle = new JTextField(20);
        JTextField txtCredits = new JTextField("3", 6);

        JTextArea taComponents = new JTextArea(6, 28);
        taComponents.setLineWrap(true);
        taComponents.setWrapStyleWord(true);
        taComponents.setText("Assignment=0.4\nExam=0.6"); // helpful default example

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addRow(form, gbc, 0, "Course Code:", txtCode);
        addRow(form, gbc, 1, "Course Title:", txtTitle);
        addRow(form, gbc, 2, "Credit Hours:", txtCredits);

        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0; gbc.anchor = GridBagConstraints.NORTHWEST;
        form.add(new JLabel("Components (name=weight):"), gbc);
        gbc.gridx = 1; gbc.gridy = 3; gbc.weightx = 1;
        form.add(new JScrollPane(taComponents), gbc);

        int r = JOptionPane.showConfirmDialog(this, form, "Add Course", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r != JOptionPane.OK_OPTION) return; // user canceled

        // validate required inputs before calling service
        String code = UiValidators.requireText(this, txtCode, "Course code");
        if (code == null) return;
        String title = UiValidators.requireText(this, txtTitle, "Course title");
        if (title == null) return;
        Integer credits = UiValidators.requireInt(this, txtCredits, "Credit hours", 1);
        if (credits == null) return;

        List<CourseComponent> comps;
        try {
            // parse "Name=0.4" lines into CourseComponent list
            comps = parseComponents(taComponents.getText());
        } catch (Exception ex) {
            UiDialogs.error(this, "Invalid components format.\nExample:\nAssignment=0.4\nExam=0.6");
            return;
        }

        try {
            Course c = new Course(code, title, credits);
            c.setComponents(comps);
            ctx.courses().addCourse(c); // service enforces role + validation rules
            UiDialogs.info(this, "Course added: " + c.getCourseCode());
            refresh();
        } catch (Exception ex) {
            UiDialogs.error(this, "Failed to add course.", ex);
        }
    }

    private void editCourse() {
        Course c = selectedCourse();
        if (c == null) {
            UiDialogs.warn(this, "Select a course first.");
            return;
        }

        JTextField txtTitle = new JTextField(c.getCourseTitle(), 20);
        JTextField txtCredits = new JTextField(String.valueOf(c.getCreditHours()), 6);

        JTextArea taComponents = new JTextArea(6, 28);
        taComponents.setLineWrap(true);
        taComponents.setWrapStyleWord(true);
        taComponents.setText(componentsToText(c.getComponents())); // prefill for easier editing

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addRow(form, gbc, 0, "Course Code:", new JLabel(c.getCourseCode())); // code stays immutable here
        addRow(form, gbc, 1, "Course Title:", txtTitle);
        addRow(form, gbc, 2, "Credit Hours:", txtCredits);

        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0; gbc.anchor = GridBagConstraints.NORTHWEST;
        form.add(new JLabel("Components (name=weight):"), gbc);
        gbc.gridx = 1; gbc.gridy = 3; gbc.weightx = 1;
        form.add(new JScrollPane(taComponents), gbc);

        int r = JOptionPane.showConfirmDialog(this, form, "Edit Course", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r != JOptionPane.OK_OPTION) return; // user canceled

        String title = UiValidators.requireText(this, txtTitle, "Course title");
        if (title == null) return;
        Integer credits = UiValidators.requireInt(this, txtCredits, "Credit hours", 1);
        if (credits == null) return;

        List<CourseComponent> comps;
        try {
            comps = parseComponents(taComponents.getText()); // ensure format is valid before update
        } catch (Exception ex) {
            UiDialogs.error(this, "Invalid components format.\nExample:\nAssignment=0.4\nExam=0.6");
            return;
        }

        try {
            Course updated = new Course(c.getCourseCode(), title, credits);
            updated.setComponents(comps);
            boolean ok = ctx.courses().updateCourse(updated);
            if (ok) UiDialogs.info(this, "Course updated.");
            else UiDialogs.warn(this, "Update failed.");
            refresh();
        } catch (Exception ex) {
            UiDialogs.error(this, "Failed to update course.", ex);
        }
    }

    private List<CourseComponent> parseComponents(String text) {
        List<CourseComponent> out = new ArrayList<>();
        String t = (text == null) ? "" : text.trim();
        if (t.isEmpty()) throw new IllegalArgumentException("Empty components");

        // expected format: each line "Name=0.4"
        String[] lines = t.split("\\R");
        for (String line : lines) {
            String s = line.trim();
            if (s.isEmpty()) continue;
            String[] parts = s.split("=");
            if (parts.length != 2) throw new IllegalArgumentException("Bad line: " + s);
            String name = parts[0].trim();
            double w = Double.parseDouble(parts[1].trim());
            out.add(new CourseComponent(name, w));
        }
        return out;
    }

    private String componentsToText(List<CourseComponent> comps) {
        if (comps == null || comps.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (CourseComponent cc : comps) {
            if (cc == null) continue;
            sb.append(cc.getComponentName()).append("=").append(cc.getWeightage()).append("\n");
        }
        return sb.toString().trim();
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, Component field) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1; gbc.gridy = row; gbc.weightx = 1;
        panel.add(field, gbc);
    }
}
