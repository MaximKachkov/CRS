package com.mycompany.crsproject.ui.panels;

import com.mycompany.crsproject.model.*;
import com.mycompany.crsproject.service.RecoveryPlanService;
import com.mycompany.crsproject.ui.AppContext;
import com.mycompany.crsproject.ui.UiDialogs;
import com.mycompany.crsproject.ui.UiValidators;
import com.mycompany.crsproject.ui.tablemodels.RecoveryRecommendationTableModel;
import com.mycompany.crsproject.ui.tablemodels.RecoveryTaskTableModel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class RecoveryPlanPanel extends JPanel {

    private final AppContext ctx;

    private JTextField txtSearchStudent;
    private JTable tblPlans;
    private RecoveryPlanTableModel planModel;

    private JLabel lblPlanInfo;
    private RecoveryTaskTableModel taskModel;
    private RecoveryRecommendationTableModel recModel;

    private JTable tblTasks;
    private JTable tblRecs;

    private JLabel lblStatus;

    public RecoveryPlanPanel() {
        this(new AppContext());
    }

    public RecoveryPlanPanel(AppContext ctx) {
        this.ctx = (ctx == null) ? new AppContext() : ctx; // panel should work even if caller passes null
        buildUi();
        refreshPlans(); // populate plans list
    }

    private void buildUi() {
        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(14, 14, 14, 14));

        JLabel title = new JLabel("Recovery Plans");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
        add(title, BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setResizeWeight(0.35); // left list smaller than right details

        split.setLeftComponent(buildLeft());
        split.setRightComponent(buildRight());

        add(split, BorderLayout.CENTER);

        lblStatus = new JLabel("Ready");
        lblStatus.setBorder(new EmptyBorder(6, 0, 0, 0));
        add(lblStatus, BorderLayout.SOUTH);
    }

    private JComponent buildLeft() {
        JPanel left = new JPanel(new BorderLayout(10, 10));

        JPanel search = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        txtSearchStudent = new JTextField(14);
        JButton btnFilter = new JButton("Filter");
        JButton btnClear = new JButton("Clear");
        JButton btnRefresh = new JButton("Refresh");

        btnFilter.addActionListener(e -> applyFilter()); // filter by studentId substring
        btnClear.addActionListener(e -> { txtSearchStudent.setText(""); applyFilter(); }); // quick reset
        btnRefresh.addActionListener(e -> refreshPlans()); // re-fetch from service

        search.add(new JLabel("Student ID:"));
        search.add(txtSearchStudent);
        search.add(btnFilter);
        search.add(btnClear);
        search.add(btnRefresh);

        planModel = new RecoveryPlanTableModel();
        tblPlans = new JTable(planModel);
        tblPlans.setRowHeight(26);
        tblPlans.setFillsViewportHeight(true);
        tblPlans.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // when plan selection changes, update right-side details
        tblPlans.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) showSelectedPlanDetails();
        });

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton btnCreate = new JButton("Create Plan");
        JButton btnRecordOutcome = new JButton("Record Outcome");
        actions.add(btnCreate);
        actions.add(btnRecordOutcome);

        btnCreate.addActionListener(e -> createPlan());         // opens plan creation dialog
        btnRecordOutcome.addActionListener(e -> recordOutcome()); // opens outcome dialog

        left.add(search, BorderLayout.NORTH);
        left.add(new JScrollPane(tblPlans), BorderLayout.CENTER);
        left.add(actions, BorderLayout.SOUTH);

        return left;
    }

    private JComponent buildRight() {
        JPanel right = new JPanel(new BorderLayout(10, 10));

        lblPlanInfo = new JLabel("Select a recovery plan to view details.");
        lblPlanInfo.setBorder(new EmptyBorder(6, 6, 6, 6));

        // Tabs for tasks + recommendations
        JTabbedPane tabs = new JTabbedPane();

        taskModel = new RecoveryTaskTableModel();
        tblTasks = new JTable(taskModel);
        tblTasks.setRowHeight(26);
        tblTasks.setFillsViewportHeight(true);
        tblTasks.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        recModel = new RecoveryRecommendationTableModel();
        tblRecs = new JTable(recModel);
        tblRecs.setRowHeight(26);
        tblRecs.setFillsViewportHeight(true);
        tblRecs.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        tabs.addTab("Tasks", buildTasksTab());
        tabs.addTab("Recommendations", buildRecsTab());

        right.add(lblPlanInfo, BorderLayout.NORTH);
        right.add(tabs, BorderLayout.CENTER);

        return right;
    }

    private JComponent buildTasksTab() {
        JPanel p = new JPanel(new BorderLayout(10, 10));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton btnAdd = new JButton("Add Task");
        JButton btnEdit = new JButton("Edit Task");
        JButton btnStatus = new JButton("Change Status");
        JButton btnRemove = new JButton("Remove Task");

        btnAdd.addActionListener(e -> addTask());             // append a new task
        btnEdit.addActionListener(e -> editTask());           // update task details
        btnStatus.addActionListener(e -> changeTaskStatus()); // set IN_PROGRESS / DONE etc.
        btnRemove.addActionListener(e -> removeTask());       // delete selected task

        actions.add(btnAdd);
        actions.add(btnEdit);
        actions.add(btnStatus);
        actions.add(btnRemove);

        p.add(actions, BorderLayout.NORTH);
        p.add(new JScrollPane(tblTasks), BorderLayout.CENTER);
        return p;
    }

    private JComponent buildRecsTab() {
        JPanel p = new JPanel(new BorderLayout(10, 10));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton btnAdd = new JButton("Add Recommendation");
        JButton btnEdit = new JButton("Edit");
        JButton btnRemove = new JButton("Remove");

        btnAdd.addActionListener(e -> addRecommendation());   // create new recommendation
        btnEdit.addActionListener(e -> editRecommendation()); // change recommendation text
        btnRemove.addActionListener(e -> removeRecommendation()); // delete recommendation

        actions.add(btnAdd);
        actions.add(btnEdit);
        actions.add(btnRemove);

        p.add(actions, BorderLayout.NORTH);
        p.add(new JScrollPane(tblRecs), BorderLayout.CENTER);
        return p;
    }

    private void refreshPlans() {
        try {
            // service call may be access restricted depending on role
            List<RecoveryPlan> plans = ctx.recovery().getAllPlans();
            planModel.setPlans(plans);
            lblStatus.setText("Loaded plans: " + (plans == null ? 0 : plans.size()));

            // clear right-side tables until a plan is selected
            taskModel.setTasks(List.of());
            recModel.setRecommendations(List.of());
            lblPlanInfo.setText("Select a recovery plan to view details.");
        } catch (Exception ex) {
            planModel.setPlans(List.of());
            lblStatus.setText("Error / access denied.");
            UiDialogs.error(this, "Unable to load recovery plans.\n" + ex.getMessage());
        }
    }

    private void applyFilter() {
        String sid = txtSearchStudent.getText() == null ? "" : txtSearchStudent.getText().trim();
        if (sid.isEmpty()) {
            planModel.applyStudentFilter(null); // reset to all
            lblStatus.setText("Filter cleared.");
        } else {
            planModel.applyStudentFilter(sid); // substring filter
            lblStatus.setText("Filtered by studentId=" + sid);
        }
    }

    private RecoveryPlan selectedPlan() {
        int row = tblPlans.getSelectedRow();
        if (row < 0) return null;
        return planModel.getPlanAt(tblPlans.convertRowIndexToModel(row)); // convert due to filtering/sorting
    }

    private void showSelectedPlanDetails() {
        RecoveryPlan p = selectedPlan();
        if (p == null) return;

        String sid = (p.getStudent() == null) ? "?" : p.getStudent().getStudentId();
        String sname = (p.getStudent() == null) ? "?" : p.getStudent().getName();
        String ccode = (p.getCourse() == null) ? "?" : p.getCourse().getCourseCode();
        String attempt = "Attempt " + p.getAttemptNumber();
        String prog = p.getProgressPercent() + "%";

        String result = (p.getResult() == null) ? "Not completed" : ("Completed: " + p.getResult().getFinalGrade().toDisplayString());

        // quick summary line at top
        lblPlanInfo.setText("<html><b>" + sid + "</b> - " + sname
                + " &nbsp;&nbsp;|&nbsp;&nbsp; <b>" + ccode + "</b>"
                + " &nbsp;&nbsp;|&nbsp;&nbsp; " + attempt
                + " &nbsp;&nbsp;|&nbsp;&nbsp; Progress: <b>" + prog + "</b>"
                + " &nbsp;&nbsp;|&nbsp;&nbsp; " + result + "</html>");

        // push plan details into the two tables
        taskModel.setTasks(p.getTasks() == null ? List.of() : p.getTasks());
        recModel.setRecommendations(p.getRecommendations() == null ? List.of() : p.getRecommendations());
    }

    private void createPlan() {
        List<Student> students;
        List<Course> courses;
        try {
            // both lists are needed for the create dialog
            students = ctx.students().getAllStudents();
            courses = ctx.courses().getAllCourses();
        } catch (Exception ex) {
            UiDialogs.error(this, "Cannot load students/courses.\n" + ex.getMessage());
            return;
        }

        JComboBox<Student> cmbStudent = new JComboBox<>(students.toArray(new Student[0]));
        JComboBox<Course> cmbCourse = new JComboBox<>(courses.toArray(new Course[0]));
        JTextField txtAttempt = new JTextField("2", 6);
        JTextField txtEmail = new JTextField("", 18);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addRow(form, gbc, 0, "Student:", cmbStudent);
        addRow(form, gbc, 1, "Course:", cmbCourse);
        addRow(form, gbc, 2, "Attempt (2 or 3):", txtAttempt);
        addRow(form, gbc, 3, "Notify Email (optional):", txtEmail);

        int r = JOptionPane.showConfirmDialog(this, form, "Create Recovery Plan", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r != JOptionPane.OK_OPTION) return; // cancel

        Student s = (Student) cmbStudent.getSelectedItem();
        Course c = (Course) cmbCourse.getSelectedItem();
        Integer attempt = UiValidators.requireInt(this, txtAttempt, "Attempt", 2);
        if (attempt == null) return;

        String email = txtEmail.getText() == null ? "" : txtEmail.getText().trim();

        try {
            // service layer enforces attempt policy and authorization rules
            RecoveryPlan plan = ctx.recovery().createPlan(s, c, attempt, email);
            UiDialogs.info(this, "Plan created for " + s.getStudentId() + " / " + c.getCourseCode() + " attempt " + attempt);
            refreshPlans();
            selectPlan(plan); // try to highlight the new plan
        } catch (Exception ex) {
            UiDialogs.error(this, "Failed to create plan.\n" + ex.getMessage());
        }
    }

    private void selectPlan(RecoveryPlan plan) {
        if (plan == null) return;
        // find matching plan row after refresh and select it in the table
        for (int i = 0; i < planModel.getRowCount(); i++) {
            RecoveryPlan p = planModel.getPlanAt(i);
            if (sameKey(p, plan)) {
                int view = tblPlans.convertRowIndexToView(i);
                tblPlans.getSelectionModel().setSelectionInterval(view, view);
                tblPlans.scrollRectToVisible(tblPlans.getCellRect(view, 0, true));
                return;
            }
        }
    }

    private boolean sameKey(RecoveryPlan a, RecoveryPlan b) {
        if (a == null || b == null) return false;
        if (a.getStudent() == null || b.getStudent() == null) return false;
        if (a.getCourse() == null || b.getCourse() == null) return false;
        return a.getStudent().getStudentId().equalsIgnoreCase(b.getStudent().getStudentId())
                && a.getCourse().getCourseCode().equalsIgnoreCase(b.getCourse().getCourseCode())
                && a.getAttemptNumber() == b.getAttemptNumber();
    }

    private void addTask() {
        RecoveryPlan plan = selectedPlan();
        if (plan == null) { UiDialogs.warn(this, "Select a plan first."); return; }

        JTextField txtDesc = new JTextField(22);
        JTextField txtW1 = new JTextField("1", 6);
        JTextField txtW2 = new JTextField("1", 6);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addRow(form, gbc, 0, "Description:", txtDesc);
        addRow(form, gbc, 1, "Week Start:", txtW1);
        addRow(form, gbc, 2, "Week End:", txtW2);

        int r = JOptionPane.showConfirmDialog(this, form, "Add Task", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r != JOptionPane.OK_OPTION) return; // cancel

        String desc = UiValidators.requireText(this, txtDesc, "Description");
        if (desc == null) return;
        Integer w1 = UiValidators.requireInt(this, txtW1, "Week start", 1);
        if (w1 == null) return;
        Integer w2 = UiValidators.requireInt(this, txtW2, "Week end", 1);
        if (w2 == null) return;

        try {
            // service validates plan state + role permissions
            ctx.recovery().addTask(plan, new RecoveryTask(desc, w1, w2));
            refreshPlans();
        } catch (Exception ex) {
            UiDialogs.error(this, "Failed to add task.\n" + ex.getMessage());
        }
    }

    private void editTask() {
        RecoveryPlan plan = selectedPlan();
        if (plan == null) { UiDialogs.warn(this, "Select a plan first."); return; }

        int row = tblTasks.getSelectedRow();
        if (row < 0) { UiDialogs.warn(this, "Select a task first."); return; }

        int idx = tblTasks.convertRowIndexToModel(row);
        RecoveryTask t = taskModel.getTaskAt(idx);
        if (t == null) return;

        JTextField txtDesc = new JTextField(t.getDescription(), 22);
        JTextField txtW1 = new JTextField(String.valueOf(t.getWeekStart()), 6);
        JTextField txtW2 = new JTextField(String.valueOf(t.getWeekEnd()), 6);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addRow(form, gbc, 0, "Description:", txtDesc);
        addRow(form, gbc, 1, "Week Start:", txtW1);
        addRow(form, gbc, 2, "Week End:", txtW2);

        int r = JOptionPane.showConfirmDialog(this, form, "Edit Task", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r != JOptionPane.OK_OPTION) return; // cancel

        String desc = UiValidators.requireText(this, txtDesc, "Description");
        if (desc == null) return;
        Integer w1 = UiValidators.requireInt(this, txtW1, "Week start", 1);
        if (w1 == null) return;
        Integer w2 = UiValidators.requireInt(this, txtW2, "Week end", 1);
        if (w2 == null) return;

        try {
            // service enforces "not completed" constraint before allowing edits
            ctx.recovery().updateTaskDetails(plan, idx, desc, w1, w2);
            refreshPlans();
        } catch (Exception ex) {
            UiDialogs.error(this, "Failed to update task.\n" + ex.getMessage());
        }
    }

    private void changeTaskStatus() {
        RecoveryPlan plan = selectedPlan();
        if (plan == null) { UiDialogs.warn(this, "Select a plan first."); return; }

        int row = tblTasks.getSelectedRow();
        if (row < 0) { UiDialogs.warn(this, "Select a task first."); return; }
        int idx = tblTasks.convertRowIndexToModel(row);

        JComboBox<RecoveryStatus> cmb = new JComboBox<>(RecoveryStatus.values());

        int r = JOptionPane.showConfirmDialog(this, cmb, "Select New Status", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r != JOptionPane.OK_OPTION) return; // cancel

        RecoveryStatus status = (RecoveryStatus) cmb.getSelectedItem();

        try {
            ctx.recovery().updateTaskStatus(plan, idx, status); // persist status update
            refreshPlans();
        } catch (Exception ex) {
            UiDialogs.error(this, "Failed to update status.\n" + ex.getMessage());
        }
    }

    private void removeTask() {
        RecoveryPlan plan = selectedPlan();
        if (plan == null) { UiDialogs.warn(this, "Select a plan first."); return; }

        int row = tblTasks.getSelectedRow();
        if (row < 0) { UiDialogs.warn(this, "Select a task first."); return; }
        int idx = tblTasks.convertRowIndexToModel(row);

        if (!UiDialogs.confirm(this, "Remove selected task?")) return; // safety confirm

        try {
            ctx.recovery().removeTask(plan, idx); // delete task from plan
            refreshPlans();
        } catch (Exception ex) {
            UiDialogs.error(this, "Failed to remove task.\n" + ex.getMessage());
        }
    }

    private void addRecommendation() {
        RecoveryPlan plan = selectedPlan();
        if (plan == null) { UiDialogs.warn(this, "Select a plan first."); return; }

        JTextArea ta = new JTextArea(5, 28);
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);

        int r = JOptionPane.showConfirmDialog(this, new JScrollPane(ta), "Add Recommendation", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r != JOptionPane.OK_OPTION) return; // cancel

        String text = ta.getText() == null ? "" : ta.getText().trim();
        if (text.isEmpty()) { UiDialogs.warn(this, "Recommendation text cannot be empty."); return; }

        try {
            // role used to track who added recommendation
            String byRole = ctx.currentRole();
            ctx.recovery().addRecommendation(plan, text, byRole);
            refreshPlans();
        } catch (Exception ex) {
            UiDialogs.error(this, "Failed to add recommendation.\n" + ex.getMessage());
        }
    }

    private void editRecommendation() {
        RecoveryPlan plan = selectedPlan();
        if (plan == null) { UiDialogs.warn(this, "Select a plan first."); return; }

        int row = tblRecs.getSelectedRow();
        if (row < 0) { UiDialogs.warn(this, "Select a recommendation first."); return; }

        int idx = tblRecs.convertRowIndexToModel(row);
        RecoveryRecommendation rec = recModel.getRecommendationAt(idx);
        if (rec == null) return;

        JTextArea ta = new JTextArea(6, 28);
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
        ta.setText(rec.getText()); // prefill current text

        int r = JOptionPane.showConfirmDialog(this, new JScrollPane(ta), "Edit Recommendation", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r != JOptionPane.OK_OPTION) return; // cancel

        String text = ta.getText() == null ? "" : ta.getText().trim();
        if (text.isEmpty()) { UiDialogs.warn(this, "Text cannot be empty."); return; }

        try {
            boolean ok = ctx.recovery().updateRecommendation(plan, rec.getRecommendationId(), text);
            if (!ok) UiDialogs.warn(this, "Recommendation not found.");
            refreshPlans();
        } catch (Exception ex) {
            UiDialogs.error(this, "Failed to edit recommendation.\n" + ex.getMessage());
        }
    }

    private void removeRecommendation() {
        RecoveryPlan plan = selectedPlan();
        if (plan == null) { UiDialogs.warn(this, "Select a plan first."); return; }

        int row = tblRecs.getSelectedRow();
        if (row < 0) { UiDialogs.warn(this, "Select a recommendation first."); return; }

        int idx = tblRecs.convertRowIndexToModel(row);
        RecoveryRecommendation rec = recModel.getRecommendationAt(idx);
        if (rec == null) return;

        if (!UiDialogs.confirm(this, "Remove recommendation " + rec.getRecommendationId() + "?")) return; // confirm delete

        try {
            boolean ok = ctx.recovery().removeRecommendation(plan, rec.getRecommendationId());
            if (!ok) UiDialogs.warn(this, "Remove failed.");
            refreshPlans();
        } catch (Exception ex) {
            UiDialogs.error(this, "Failed to remove recommendation.\n" + ex.getMessage());
        }
    }

    private void recordOutcome() {
        RecoveryPlan plan = selectedPlan();
        if (plan == null) { UiDialogs.warn(this, "Select a plan first."); return; }
        if (plan.getCourse() == null) { UiDialogs.warn(this, "Plan has no course."); return; }

        JComboBox<GradeScale> cmbGrade = new JComboBox<>(GradeScale.values());
        JTextField txtEmail = new JTextField("", 18);

        // components UI based on course definition
        List<CourseComponent> comps = plan.getCourse().getComponents();
        if (comps == null || comps.isEmpty()) {
            UiDialogs.error(this, "Course has no assessment components.");
            return;
        }

        JPanel compBox = new JPanel();
        compBox.setLayout(new BoxLayout(compBox, BoxLayout.Y_AXIS));
        List<JCheckBox> checks = new ArrayList<>();

        for (CourseComponent cc : comps) {
            JCheckBox cb = new JCheckBox(cc.getComponentName() + " (" + (cc.getWeightage() * 100) + "%)");
            // sensible defaults:
            cb.setSelected(plan.getAttemptNumber() == 3); // attempt 3 usually all passed after retake
            checks.add(cb);
            compBox.add(cb);
        }

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addRow(form, gbc, 0, "Final Grade:", cmbGrade);
        addRow(form, gbc, 1, "Notify Email (optional):", txtEmail);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0; gbc.anchor = GridBagConstraints.NORTHWEST;
        form.add(new JLabel("Components passed:"), gbc);
        gbc.gridx = 1; gbc.gridy = 2; gbc.weightx = 1;
        form.add(new JScrollPane(compBox), gbc);

        int r = JOptionPane.showConfirmDialog(this, form, "Record Recovery Outcome", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r != JOptionPane.OK_OPTION) return; // cancel

        GradeScale grade = (GradeScale) cmbGrade.getSelectedItem();
        String email = txtEmail.getText() == null ? "" : txtEmail.getText().trim();

        List<AssessmentComponentResult> updated = new ArrayList<>();

        if (plan.getAttemptNumber() == 2) {
            // attempt 2: provide only selected components as "passed=true"
            for (int i = 0; i < comps.size(); i++) {
                if (checks.get(i).isSelected()) {
                    CourseComponent cc = comps.get(i);
                    updated.add(new AssessmentComponentResult(cc.getComponentName(), cc.getWeightage(), true));
                }
            }
        } else {
            // attempt 3: include ALL components (selected = passed)
            for (int i = 0; i < comps.size(); i++) {
                CourseComponent cc = comps.get(i);
                boolean passed = checks.get(i).isSelected();
                updated.add(new AssessmentComponentResult(cc.getComponentName(), cc.getWeightage(), passed));
            }
        }

        try {
            // service will enforce attempt rules + update student records
            ctx.recovery().recordRecoveryOutcome(plan, grade, updated, ctx.currentRole(), email);
            UiDialogs.info(this, "Outcome recorded.");
            refreshPlans();
        } catch (Exception ex) {
            UiDialogs.error(this, "Failed to record outcome.\n" + ex.getMessage());
        }
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, Component field) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1; gbc.gridy = row; gbc.weightx = 1;
        panel.add(field, gbc);
    }

    // --- inner table model for plans list ---
    private static class RecoveryPlanTableModel extends AbstractTableModel {
        private final String[] cols = {"Student", "Course", "Attempt", "Progress", "Status"};
        private List<RecoveryPlan> all = new ArrayList<>();
        private List<RecoveryPlan> view = new ArrayList<>();

        public void setPlans(List<RecoveryPlan> plans) {
            all = (plans == null) ? new ArrayList<>() : new ArrayList<>(plans); // store full list
            view = new ArrayList<>(all); // view is filtered copy
            fireTableDataChanged();
        }

        public void applyStudentFilter(String studentId) {
            if (studentId == null || studentId.isBlank()) {
                view = new ArrayList<>(all); // no filter
            } else {
                String key = studentId.trim().toLowerCase();
                List<RecoveryPlan> out = new ArrayList<>();
                for (RecoveryPlan p : all) {
                    if (p == null || p.getStudent() == null) continue;
                    String sid = p.getStudent().getStudentId();
                    if (sid != null && sid.trim().toLowerCase().contains(key)) out.add(p);
                }
                view = out;
            }
            fireTableDataChanged(); // refresh table after filter change
        }

        public RecoveryPlan getPlanAt(int row) {
            if (row < 0 || row >= view.size()) return null;
            return view.get(row);
        }

        @Override public int getRowCount() { return view.size(); }
        @Override public int getColumnCount() { return cols.length; }
        @Override public String getColumnName(int c) { return cols[c]; }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            RecoveryPlan p = getPlanAt(rowIndex);
            if (p == null) return "";
            String sid = p.getStudent() == null ? "" : p.getStudent().getStudentId();
            String cc = p.getCourse() == null ? "" : p.getCourse().getCourseCode();
            return switch (columnIndex) {
                case 0 -> sid;
                case 1 -> cc;
                case 2 -> p.getAttemptNumber();
                case 3 -> p.getProgressPercent() + "%";
                case 4 -> (p.getResult() == null) ? "OPEN" : "COMPLETED";
                default -> "";
            };
        }
    }
}
