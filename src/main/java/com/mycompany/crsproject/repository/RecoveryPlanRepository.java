package com.mycompany.crsproject.repository;

import com.mycompany.crsproject.model.RecoveryPlan;
import com.mycompany.crsproject.util.FileStorageUtil;

import java.util.ArrayList;
import java.util.List;

public class RecoveryPlanRepository implements Repository<RecoveryPlan> {

    private static final String FILE = "recovery_plans.dat";

    @Override
    public List<RecoveryPlan> findAll() {
        // always return a usable list (avoid null checks everywhere)
        List<RecoveryPlan> list = FileStorageUtil.readList(FILE);
        return list == null ? new ArrayList<>() : list;
    }

    @Override
    public void saveAll(List<RecoveryPlan> entities) {
        // persist recovery plans list
        FileStorageUtil.writeList(FILE, entities);
    }

    @Override
    public void add(RecoveryPlan entity) {
        // append one plan and persist immediately
        List<RecoveryPlan> list = findAll();
        list.add(entity);
        saveAll(list);
    }

    public void update(RecoveryPlan plan) {
        // update existing plan if found, otherwise insert it
        if (plan == null) return;

        List<RecoveryPlan> list = findAll();

        int index = indexOf(list, plan);
        if (index >= 0) {
            list.set(index, plan); // replace existing record
        } else {
            list.add(plan); // add as new record if not found
        }

        saveAll(list);
    }

    private int indexOf(List<RecoveryPlan> list, RecoveryPlan plan) {
        // find matching plan by (studentId + courseCode + attemptNumber)
        if (list == null || plan == null) return -1;
        if (plan.getStudent() == null || plan.getCourse() == null) return -1;

        String sid = norm(plan.getStudent().getStudentId());
        String ccode = norm(plan.getCourse().getCourseCode());
        int attempt = plan.getAttemptNumber();

        if (sid.isEmpty() || ccode.isEmpty()) return -1;

        for (int i = 0; i < list.size(); i++) {
            RecoveryPlan p = list.get(i);
            if (p == null || p.getStudent() == null || p.getCourse() == null) continue;

            boolean sameStudent = sid.equals(norm(p.getStudent().getStudentId()));
            boolean sameCourse = ccode.equals(norm(p.getCourse().getCourseCode()));
            boolean sameAttempt = attempt == p.getAttemptNumber();

            if (sameStudent && sameCourse && sameAttempt) return i;
        }
        return -1;
    }

    private String norm(String v) {
        // normalize comparisons to avoid case/space issues
        return v == null ? "" : v.trim().toLowerCase();
    }

}
