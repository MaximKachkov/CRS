package com.mycompany.crsproject.service;

import com.mycompany.crsproject.model.*;
import com.mycompany.crsproject.repository.RecoveryPlanRepository;
import com.mycompany.crsproject.repository.StudentRepository;
import com.mycompany.crsproject.util.IdGeneratorUtil;
import com.mycompany.crsproject.util.ValidationUtil;

import java.time.LocalDateTime;
import java.util.*;

public class RecoveryPlanService {

    private final RecoveryPlanRepository recoveryPlanRepository;
    private final StudentRepository studentRepository;
    private final EmailNotificationService emailNotificationService;
    private final AuthorizationService authorizationService;
    private final AuditLogService auditLogService;
    private final EligibilityService eligibilityService;

    public RecoveryPlanService() {
        // default wiring for normal app usage
        this.recoveryPlanRepository = new RecoveryPlanRepository();
        this.studentRepository = new StudentRepository();
        this.emailNotificationService = new EmailNotificationService();
        this.authorizationService = new AuthorizationService();
        this.auditLogService = new AuditLogService();
        this.eligibilityService = new EligibilityService();
    }

    public List<RecoveryPlan> getAllPlans() {
        // staff roles can view recovery plans
        authorizationService.requireRecoveryPlanView(SessionContext.getCurrentUser());
        List<RecoveryPlan> all = recoveryPlanRepository.findAll();
        return all == null ? new ArrayList<>() : all;
    }

    public List<RecoveryPlan> getPlansForStudent(String studentId) {
        // staff roles can view recovery plans
        authorizationService.requireRecoveryPlanView(SessionContext.getCurrentUser());

        List<RecoveryPlan> all = recoveryPlanRepository.findAll();
        List<RecoveryPlan> out = new ArrayList<>();
        if (all == null) return out;

        // normalize input to avoid case/space issues
        String sid = safe(studentId).trim();
        if (sid.isEmpty()) return out;

        for (RecoveryPlan p : all) {
            if (p == null || p.getStudent() == null) continue;
            String psid = safe(p.getStudent().getStudentId()).trim();
            if (sid.equalsIgnoreCase(psid)) out.add(p);
        }
        return out;
    }

    public RecoveryPlan findPlan(String studentId, String courseCode, int attemptNumber) {
        // staff roles can view recovery plans
        authorizationService.requireRecoveryPlanView(SessionContext.getCurrentUser());

        String sid = safe(studentId).trim();
        String cc = safe(courseCode).trim();
        if (sid.isEmpty() || cc.isEmpty()) return null;

        List<RecoveryPlan> all = recoveryPlanRepository.findAll();
        if (all == null) return null;

        // match plan by student + course + attempt number
        for (RecoveryPlan p : all) {
            if (p == null || p.getStudent() == null || p.getCourse() == null) continue;

            boolean sameStudent = sid.equalsIgnoreCase(safe(p.getStudent().getStudentId()).trim());
            boolean sameCourse = cc.equalsIgnoreCase(safe(p.getCourse().getCourseCode()).trim());
            boolean sameAttempt = attemptNumber == p.getAttemptNumber();

            if (sameStudent && sameCourse && sameAttempt) return p;
        }
        return null;
    }

    public int getHighestAttemptSoFar(Student student, Course course) {
        // staff roles can view recovery plans
        authorizationService.requireRecoveryPlanView(SessionContext.getCurrentUser());

        List<RecoveryPlan> all = recoveryPlanRepository.findAll();
        int max = 0;
        if (all == null || student == null || course == null) return 0;

        String sid = safe(student.getStudentId()).trim();
        String ccode = safe(course.getCourseCode()).trim();
        if (sid.isEmpty() || ccode.isEmpty()) return 0;

        // scan existing plans to find max attempt used so far
        for (RecoveryPlan p : all) {
            if (p == null || p.getStudent() == null || p.getCourse() == null) continue;

            boolean sameStudent = sid.equalsIgnoreCase(safe(p.getStudent().getStudentId()).trim());
            boolean sameCourse = ccode.equalsIgnoreCase(safe(p.getCourse().getCourseCode()).trim());

            if (sameStudent && sameCourse) {
                if (p.getAttemptNumber() > max) max = p.getAttemptNumber();
            }
        }
        return max;
    }

    public List<String> listFailedComponents(Student student, Course course) {
        // staff roles can view recovery plans
        authorizationService.requireRecoveryPlanView(SessionContext.getCurrentUser());

        List<String> failed = new ArrayList<>();
        if (student == null || course == null) return failed;
        if (student.getGrades() == null) return failed;

        String ccode = safe(course.getCourseCode()).trim();
        if (ccode.isEmpty()) return failed;

        // find matching course grade record and collect failed component names
        for (GradeRecord gr : student.getGrades()) {
            if (gr == null || gr.getCourse() == null) continue;
            if (!ccode.equalsIgnoreCase(safe(gr.getCourse().getCourseCode()).trim())) continue;

            if (gr.getComponentResults() == null) continue;

            for (AssessmentComponentResult r : gr.getComponentResults()) {
                if (r != null && !r.isPassed() && r.getComponentName() != null && !r.getComponentName().isBlank()) {
                    failed.add(r.getComponentName().trim());
                }
            }
        }
        return failed;
    }

    public RecoveryPlan createPlan(Student student, Course course, int attemptNumber, String notifyEmail) {
        // only Course Admin / Instructor can manage recovery plans
        authorizationService.requireRecoveryPlanManage(SessionContext.getCurrentUser());

        if (student == null) throw new ServiceException("Student cannot be null");
        if (course == null) throw new ServiceException("Course cannot be null");

        // attempt 1 is the original course attempt, so recovery attempts start at 2
        if (attemptNumber < 2 || attemptNumber > 3) {
            throw new ServiceException("Recovery plan attempt must be 2 or 3 (attempt 1 is original course attempt)");
        }

        // validate email or allow blank
        String email = ValidationUtil.requireValidEmailOrBlank(notifyEmail, "notify email");

        // enforce attempt ordering rules
        int highest = getHighestAttemptSoFar(student, course);

        if (highest >= 3) throw new ServiceException("Student already used 3 attempts for this course");
        if (attemptNumber <= highest) throw new ServiceException("Attempt number must be greater than previous attempts");

        if (highest == 0 && attemptNumber != 2) {
            throw new ServiceException("First recovery plan must start at attempt 2");
        }

        // create new plan and fill default tasks
        RecoveryPlan plan = new RecoveryPlan(student, course, attemptNumber);
        plan.setTasks(generateDefaultTasks(attemptNumber));
        plan.setRecommendations(new ArrayList<>());
        plan.recalcProgress();

        recoveryPlanRepository.add(plan);

        // audit create action for traceability
        auditLogService.log(
                SessionContext.getCurrentUser(),
                AuditAction.RECOVERY_PLAN_CREATE,
                planKey(plan),
                "Created recovery plan attempt=" + attemptNumber + " failedComponents=" + listFailedComponents(student, course)
        );

        // notify student if email was provided
        sendIfEmailProvided(
                email,
                "CRS Recovery Plan Created",
                "Hello " + safe(student.getName())
                        + ",\nA recovery plan was created for course "
                        + safe(course.getCourseCode())
                        + " attempt " + attemptNumber
                        + ".\nFailed components: " + listFailedComponents(student, course)
        );

        return plan;
    }

    public void updateTaskDetails(RecoveryPlan plan,
                                  int taskIndex,
                                  String newDescription,
                                  int newWeekStart,
                                  int newWeekEnd) {

        // only Course Admin / Instructor can manage recovery plans
        authorizationService.requireRecoveryPlanManage(SessionContext.getCurrentUser());
        requirePlanNotCompleted(plan);

        if (plan == null) throw new ServiceException("Plan cannot be null");
        if (plan.getTasks() == null || plan.getTasks().isEmpty()) throw new ServiceException("Plan has no tasks");
        if (taskIndex < 0 || taskIndex >= plan.getTasks().size()) throw new ServiceException("Invalid task index");

        RecoveryTask task = plan.getTasks().get(taskIndex);
        if (task == null) throw new ServiceException("Task cannot be null");

        // update task fields first (then validate)
        task.setDescription(newDescription);
        task.setWeekStart(newWeekStart);
        task.setWeekEnd(newWeekEnd);

        validateTask(task);

        // recalc progress because tasks may affect completion %
        plan.recalcProgress();
        recoveryPlanRepository.update(plan);

        auditLogService.log(
                SessionContext.getCurrentUser(),
                AuditAction.RECOVERY_TASK_UPDATE,
                planKey(plan),
                "Updated task index=" + taskIndex
                        + " desc=" + safe(task.getDescription()).trim()
                        + " week=" + task.getWeekStart() + " to " + task.getWeekEnd()
        );
    }

    public void addTask(RecoveryPlan plan, RecoveryTask task) {
        // only Course Admin / Instructor can manage recovery plans
        authorizationService.requireRecoveryPlanManage(SessionContext.getCurrentUser());
        requirePlanNotCompleted(plan);

        if (plan == null) throw new ServiceException("Plan cannot be null");
        if (task == null) throw new ServiceException("Task cannot be null");

        validateTask(task);

        // make sure tasks list exists before adding
        if (plan.getTasks() == null) plan.setTasks(new ArrayList<>());
        plan.getTasks().add(task);
        plan.recalcProgress();
        recoveryPlanRepository.update(plan);

        auditLogService.log(
                SessionContext.getCurrentUser(),
                AuditAction.RECOVERY_TASK_ADD,
                planKey(plan),
                "Added task description=" + safe(task.getDescription()).trim()
                        + " week=" + task.getWeekStart() + " to " + task.getWeekEnd()
        );
    }

    public void updateTaskStatus(RecoveryPlan plan, int taskIndex, RecoveryStatus status) {
        // only Course Admin / Instructor can manage recovery plans
        authorizationService.requireRecoveryPlanManage(SessionContext.getCurrentUser());
        requirePlanNotCompleted(plan);

        if (plan == null) throw new ServiceException("Plan cannot be null");
        if (status == null) throw new ServiceException("Status cannot be null");
        if (plan.getTasks() == null || plan.getTasks().isEmpty()) throw new ServiceException("Plan has no tasks");
        if (taskIndex < 0 || taskIndex >= plan.getTasks().size()) throw new ServiceException("Invalid task index");

        // update status, then recalc progress
        plan.getTasks().get(taskIndex).setStatus(status);
        plan.recalcProgress();
        recoveryPlanRepository.update(plan);

        auditLogService.log(
                SessionContext.getCurrentUser(),
                AuditAction.RECOVERY_TASK_STATUS_UPDATE,
                planKey(plan),
                "Updated task index=" + taskIndex + " status=" + status
        );
    }

    public void removeTask(RecoveryPlan plan, int taskIndex) {
        // only Course Admin / Instructor can manage recovery plans
        authorizationService.requireRecoveryPlanManage(SessionContext.getCurrentUser());
        requirePlanNotCompleted(plan);

        if (plan == null) throw new ServiceException("Plan cannot be null");
        if (plan.getTasks() == null || plan.getTasks().isEmpty()) throw new ServiceException("Plan has no tasks");
        if (taskIndex < 0 || taskIndex >= plan.getTasks().size()) throw new ServiceException("Invalid task index");

        // remove task and persist updated plan
        RecoveryTask removed = plan.getTasks().remove(taskIndex);
        plan.recalcProgress();
        recoveryPlanRepository.update(plan);

        auditLogService.log(
                SessionContext.getCurrentUser(),
                AuditAction.RECOVERY_TASK_REMOVE,
                planKey(plan),
                "Removed task index=" + taskIndex + " description=" + safe(removed == null ? "" : removed.getDescription()).trim()
        );
    }

    public RecoveryRecommendation addRecommendation(RecoveryPlan plan, String text, String byRoleCode) {
        // only Course Admin / Instructor can manage recovery plans
        authorizationService.requireRecoveryPlanManage(SessionContext.getCurrentUser());
        requirePlanNotCompleted(plan);

        if (plan == null) throw new ServiceException("Plan cannot be null");

        // recommendation text must be non-empty
        String t = safe(text).trim();
        if (t.isEmpty()) throw new ServiceException("Recommendation text cannot be empty");

        if (plan.getRecommendations() == null) plan.setRecommendations(new ArrayList<>());

        // create recommendation with generated id and timestamp
        RecoveryRecommendation r = new RecoveryRecommendation(
                IdGeneratorUtil.nextRecommendationId(),
                t,
                safe(byRoleCode).trim(),
                LocalDateTime.now()
        );

        plan.getRecommendations().add(r);
        recoveryPlanRepository.update(plan);

        auditLogService.log(
                SessionContext.getCurrentUser(),
                AuditAction.RECOVERY_RECOMMENDATION_ADD,
                r.getRecommendationId(),
                "Added recommendation plan=" + planKey(plan) + " byRole=" + safe(byRoleCode).trim()
        );

        return r;
    }

    public boolean updateRecommendation(RecoveryPlan plan, String recommendationId, String newText) {
        // only Course Admin / Instructor can manage recovery plans
        authorizationService.requireRecoveryPlanManage(SessionContext.getCurrentUser());
        requirePlanNotCompleted(plan);

        if (plan == null) throw new ServiceException("Plan cannot be null");

        String rid = safe(recommendationId).trim();
        if (rid.isEmpty()) throw new ServiceException("Recommendation ID required");

        String nt = safe(newText).trim();
        if (nt.isEmpty()) throw new ServiceException("New text cannot be empty");

        if (plan.getRecommendations() == null) return false;

        // find matching recommendation by id and update its text
        for (RecoveryRecommendation r : plan.getRecommendations()) {
            if (r != null && rid.equals(safe(r.getRecommendationId()).trim())) {
                r.setText(nt);
                recoveryPlanRepository.update(plan);

                auditLogService.log(
                        SessionContext.getCurrentUser(),
                        AuditAction.RECOVERY_RECOMMENDATION_UPDATE,
                        rid,
                        "Updated recommendation plan=" + planKey(plan)
                );

                return true;
            }
        }
        return false;
    }

    public boolean removeRecommendation(RecoveryPlan plan, String recommendationId) {
        // only Course Admin / Instructor can manage recovery plans
        authorizationService.requireRecoveryPlanManage(SessionContext.getCurrentUser());
        requirePlanNotCompleted(plan);

        if (plan == null) throw new ServiceException("Plan cannot be null");

        String rid = safe(recommendationId).trim();
        if (rid.isEmpty()) throw new ServiceException("Recommendation ID required");

        if (plan.getRecommendations() == null) return false;

        // remove by predicate to keep code short and safe
        boolean removed = plan.getRecommendations().removeIf(r -> r != null && rid.equals(safe(r.getRecommendationId()).trim()));
        if (removed) {
            recoveryPlanRepository.update(plan);

            auditLogService.log(
                    SessionContext.getCurrentUser(),
                    AuditAction.RECOVERY_RECOMMENDATION_REMOVE,
                    rid,
                    "Removed recommendation plan=" + planKey(plan)
            );
        }
        return removed;
    }

    public void recordRecoveryOutcome(RecoveryPlan plan,
                                      GradeScale finalGrade,
                                      List<AssessmentComponentResult> updatedComponentResults,
                                      String recordedByRoleCode,
                                      String notifyEmail) {

        // only Instructor can record outcomes
        authorizationService.requireOutcomeRecord(SessionContext.getCurrentUser());

        if (plan == null) throw new ServiceException("Plan cannot be null");
        if (plan.getStudent() == null) throw new ServiceException("Plan has no student");
        if (plan.getCourse() == null) throw new ServiceException("Plan has no course");
        if (finalGrade == null) throw new ServiceException("Final grade is required");
        requirePlanNotCompleted(plan);

        // validate email or allow blank
        String email = ValidationUtil.requireValidEmailOrBlank(notifyEmail, "notify email");
        if (updatedComponentResults == null) updatedComponentResults = new ArrayList<>();

        Student student = plan.getStudent();
        Course course = plan.getCourse();
        int attempt = plan.getAttemptNumber();

        // components must exist for merge/validation to make sense
        if (course.getComponents() == null || course.getComponents().isEmpty()) {
            throw new ServiceException("Course must define assessment components");
        }

        // attempt 2 must explicitly update at least one failed component
        if (attempt == 2 && updatedComponentResults.isEmpty()) {
            throw new ServiceException("Attempt 2 requires at least one updated failed component");
        }

        // validate submitted components and enforce attempt rules
        validateUpdatedComponentsAgainstCourse(course, updatedComponentResults);
        enforceAttemptPolicy(student, course, attempt, updatedComponentResults);

        // update or create grade record for that course
        GradeRecord gr = findOrCreateGradeRecord(student, course);

        // merge updated results into a full component list
        List<AssessmentComponentResult> mergedFull = mergeFullComponentResults(
                course,
                gr.getComponentResults(),
                updatedComponentResults
        );

        // write back grade + component results
        gr.setGrade(finalGrade);
        gr.setComponentResults(mergedFull);

        // create a snapshot result stored inside the plan
        RecoveryResult result = new RecoveryResult(
                finalGrade,
                cloneComponents(mergedFull),
                safe(recordedByRoleCode).trim(),
                LocalDateTime.now()
        );

        plan.setResult(result);
        plan.recalcProgress();

        // persist plan + student changes
        recoveryPlanRepository.update(plan);
        studentRepository.update(student);
        updateStudentEligibilityAfterRecovery(student);

        auditLogService.log(
                SessionContext.getCurrentUser(),
                AuditAction.RECOVERY_OUTCOME_RECORDED,
                planKey(plan),
                "Recorded outcome grade=" + finalGrade.toDisplayString()
                        + " attempt=" + attempt
                        + " byRole=" + safe(recordedByRoleCode).trim()
        );

        // notify student if email was provided
        sendIfEmailProvided(
                email,
                "CRS Recovery Outcome Recorded",
                "Hello " + safe(student.getName())
                        + ",\nRecovery outcome recorded for course " + safe(course.getCourseCode())
                        + " attempt " + attempt
                        + ".\nFinal grade: " + finalGrade.toDisplayString()
        );
    }

    private void validateUpdatedComponentsAgainstCourse(Course course, List<AssessmentComponentResult> updated) {
        // ensure updated components match the course component definitions exactly
        if (course == null) throw new ServiceException("Course cannot be null");

        List<CourseComponent> comps = course.getComponents();
        if (comps == null || comps.isEmpty()) {
            throw new ServiceException("Course components are not defined");
        }

        // build allowed component name -> weight map
        Map<String, Double> allowed = new HashMap<>();
        for (CourseComponent c : comps) {
            if (c == null) continue;
            String n = safe(c.getComponentName()).trim().toLowerCase();
            if (!n.isEmpty()) allowed.put(n, c.getWeightage());
        }

        // check updated list for unknown components / duplicates / weight mismatches
        Set<String> seen = new HashSet<>();
        for (AssessmentComponentResult r : updated) {
            if (r == null) continue;

            String n = safe(r.getComponentName()).trim().toLowerCase();
            if (n.isEmpty()) throw new ServiceException("Updated component name cannot be empty");
            if (!allowed.containsKey(n)) {
                throw new ServiceException("Invalid component for course " + safe(course.getCourseCode()) + ": " + r.getComponentName());
            }

            if (!seen.add(n)) {
                throw new ServiceException("Duplicate updated component provided: " + r.getComponentName());
            }

            // weight must match course definition (so merge stays consistent)
            double expected = allowed.get(n);
            double actual = r.getWeightage();
            if (Math.abs(expected - actual) > 0.0001) {
                throw new ServiceException("Weightage mismatch for component " + r.getComponentName()
                        + ". Expected=" + expected + ", got=" + actual);
            }
        }
    }

    private void validateTask(RecoveryTask task) {
        // common task validation used for add/update
        if (task == null) throw new ServiceException("Task cannot be null");
        if (task.getDescription() == null || task.getDescription().trim().isEmpty()) {
            throw new ServiceException("Task description cannot be empty");
        }
        if (task.getWeekStart() < 1) throw new ServiceException("Task weekStart must be >= 1");
        if (task.getWeekEnd() < 1) throw new ServiceException("Task weekEnd must be >= 1");
        if (task.getWeekEnd() < task.getWeekStart()) {
            throw new ServiceException("Task weekEnd cannot be less than weekStart");
        }
    }

    private void requirePlanNotCompleted(RecoveryPlan plan) {
        // once result exists, edits are locked
        if (plan != null && plan.getResult() != null) {
            throw new ServiceException("Plan already completed. No further edits allowed.");
        }
    }

    private void updateStudentEligibilityAfterRecovery(Student student) {
        // after updating grades, eligibility may change
        if (student == null) return;
        eligibilityService.updateEligibilityFlag(student);
        studentRepository.update(student);
    }

    private void enforceAttemptPolicy(Student student,
                                      Course course,
                                      int attempt,
                                      List<AssessmentComponentResult> updatedComponentResults) {

        // only attempts 2 and 3 are valid recovery attempts
        if (attempt != 2 && attempt != 3) {
            throw new ServiceException("Recovery plan attempt must be 2 or 3");
        }

        Set<String> updatedNames = normalizeNames(updatedComponentResults);

        if (attempt == 2) {
            // attempt 2: only failed components are allowed to be updated
            Set<String> failedSet = normalizeStrings(listFailedComponents(student, course));
            for (String name : updatedNames) {
                if (!failedSet.contains(name)) {
                    throw new ServiceException(
                            "Attempt 2 policy violated: only failed components can be recovered. Invalid component: " + name
                    );
                }
            }
            return;
        }

        if (attempt == 3) {
            // attempt 3: all course components must be included
            if (course.getComponents() == null || course.getComponents().isEmpty()) {
                throw new ServiceException("Attempt 3 policy requires course components to be defined");
            }

            Set<String> required = new HashSet<>();
            for (CourseComponent c : course.getComponents()) {
                if (c != null && c.getComponentName() != null && !c.getComponentName().isBlank()) {
                    required.add(c.getComponentName().trim().toLowerCase());
                }
            }

            for (String r : required) {
                if (!updatedNames.contains(r)) {
                    throw new ServiceException("Attempt 3 policy violated: all components must be included. Missing: " + r);
                }
            }
        }
    }

    private List<AssessmentComponentResult> mergeFullComponentResults(
            Course course,
            List<AssessmentComponentResult> previous,
            List<AssessmentComponentResult> updated
    ) {
        // build a full list following the course component order
        Map<String, Boolean> prevMap = toPassedMap(previous);
        Map<String, Boolean> updMap = toPassedMap(updated);

        List<AssessmentComponentResult> merged = new ArrayList<>();

        for (CourseComponent cc : course.getComponents()) {
            if (cc == null) continue;
            String name = safe(cc.getComponentName()).trim();
            if (name.isEmpty()) continue;

            String key = name.toLowerCase();

            // updated values override previous values, otherwise default to false
            boolean passed;
            if (updMap.containsKey(key)) {
                passed = updMap.get(key);
            } else if (prevMap.containsKey(key)) {
                passed = prevMap.get(key);
            } else {
                passed = false;
            }

            merged.add(new AssessmentComponentResult(name, cc.getWeightage(), passed));
        }

        return merged;
    }

    private Map<String, Boolean> toPassedMap(List<AssessmentComponentResult> list) {
        // convert list into a quick lookup map by component name
        Map<String, Boolean> map = new HashMap<>();
        if (list == null) return map;

        for (AssessmentComponentResult r : list) {
            if (r == null) continue;
            String name = safe(r.getComponentName()).trim().toLowerCase();
            if (name.isEmpty()) continue;
            map.put(name, r.isPassed());
        }
        return map;
    }

    private Set<String> normalizeNames(List<AssessmentComponentResult> results) {
        // extract normalized component names for policy checks
        Set<String> out = new HashSet<>();
        if (results == null) return out;
        for (AssessmentComponentResult r : results) {
            if (r == null) continue;
            String n = safe(r.getComponentName()).trim().toLowerCase();
            if (!n.isEmpty()) out.add(n);
        }
        return out;
    }

    private Set<String> normalizeStrings(List<String> values) {
        // normalize string list for case-insensitive comparisons
        Set<String> out = new HashSet<>();
        if (values == null) return out;
        for (String v : values) {
            String n = safe(v).trim().toLowerCase();
            if (!n.isEmpty()) out.add(n);
        }
        return out;
    }

    private GradeRecord findOrCreateGradeRecord(Student student, Course course) {
        // ensure grades list exists so we can safely add/find
        if (student.getGrades() == null) student.setGrades(new ArrayList<>());

        String ccode = safe(course.getCourseCode()).trim();

        // reuse existing grade record for the course if present
        for (GradeRecord gr : student.getGrades()) {
            if (gr == null || gr.getCourse() == null) continue;
            if (ccode.equalsIgnoreCase(safe(gr.getCourse().getCourseCode()).trim())) return gr;
        }

        // if not found, create a new record defaulting to F
        GradeRecord created = new GradeRecord(course, GradeScale.F, student.getYear(), student.getSemester());
        student.getGrades().add(created);
        return created;
    }

    private List<AssessmentComponentResult> cloneComponents(List<AssessmentComponentResult> input) {
        // create a copy so result snapshot won't be affected by future changes
        List<AssessmentComponentResult> out = new ArrayList<>();
        if (input == null) return out;

        for (AssessmentComponentResult r : input) {
            if (r == null) continue;
            out.add(new AssessmentComponentResult(r.getComponentName(), r.getWeightage(), r.isPassed()));
        }
        return out;
    }

    private List<RecoveryTask> generateDefaultTasks(int attemptNumber) {
        // default tasks are different depending on attempt policy
        List<RecoveryTask> tasks = new ArrayList<>();

        if (attemptNumber == 2) {
            tasks.add(new RecoveryTask("Recover only failed component(s) via resubmission or resit", 1, 2));
            tasks.add(new RecoveryTask("Consult lecturer on weak areas", 3, 3));
            tasks.add(new RecoveryTask("Complete resubmission or resit", 4, 4));
        } else {
            tasks.add(new RecoveryTask("Retake all assessment components for the course", 1, 4));
            tasks.add(new RecoveryTask("Weekly progress check with instructor", 1, 4));
        }

        return tasks;
    }

    private String planKey(RecoveryPlan plan) {
        // create a stable identifier string for logs (student:course:attempt)
        if (plan == null || plan.getStudent() == null || plan.getCourse() == null) return "";
        return safe(plan.getStudent().getStudentId()).trim()
                + ":" + safe(plan.getCourse().getCourseCode()).trim()
                + ":A" + plan.getAttemptNumber();
    }

    private void sendIfEmailProvided(String email, String subject, String body) {
        // avoid sending if email was blank/not provided
        String e = safe(email).trim();
        if (e.isEmpty()) return;
        emailNotificationService.sendAndLog(e, subject, body);
    }

    private String safe(String v) {
        // helper to avoid NPE in string building
        return v == null ? "" : v;
    }
}
