package com.mycompany.crsproject.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class RecoveryPlan implements Serializable {

    private static final long serialVersionUID = 1L;

    private Student student;
    private Course course;
    private int attemptNumber;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime completedAt;

    private int progressPercent;

    private List<RecoveryTask> tasks = new ArrayList<>();
    private List<RecoveryRecommendation> recommendations = new ArrayList<>();

    private RecoveryResult result;

    public RecoveryPlan() {
        // default constructor kept for serialization
    }

    public RecoveryPlan(Student student, Course course, int attemptNumber) {
        this.student = student;
        this.course = course;
        this.attemptNumber = attemptNumber;
        // timestamps are set on creation
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
        // compute progress based on current tasks list
        recalcProgress();
    }

    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; touch(); }

    public Course getCourse() { return course; }
    public void setCourse(Course course) { this.course = course; touch(); }

    public int getAttemptNumber() { return attemptNumber; }
    public void setAttemptNumber(int attemptNumber) { this.attemptNumber = attemptNumber; touch(); }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public LocalDateTime getCompletedAt() { return completedAt; }

    public int getProgressPercent() { return progressPercent; }

    public List<RecoveryTask> getTasks() { return tasks; }
    public void setTasks(List<RecoveryTask> tasks) {
        // keep tasks list always non-null for stability
        this.tasks = (tasks == null) ? new ArrayList<>() : tasks;
        recalcProgress();
        touch();
    }

    public List<RecoveryRecommendation> getRecommendations() { return recommendations; }
    public void setRecommendations(List<RecoveryRecommendation> recommendations) {
        // keep recommendations list always non-null for stability
        this.recommendations = (recommendations == null) ? new ArrayList<>() : recommendations;
        touch();
    }

    public RecoveryResult getResult() { return result; }

    public void setResult(RecoveryResult result) {
        this.result = result;
        if (result != null) {
            // once outcome is recorded, plan is considered completed
            this.completedAt = LocalDateTime.now();
            this.progressPercent = 100;
        }
        touch();
    }

    public void recalcProgress() {
        // progress is based on completed tasks vs total tasks
        if (tasks == null || tasks.isEmpty()) {
            progressPercent = 0;
            return;
        }
        int completed = 0;
        for (RecoveryTask t : tasks) {
            if (t != null && t.getStatus() == RecoveryStatus.COMPLETED) completed++;
        }
        progressPercent = (int) Math.round((completed * 100.0) / tasks.size());
        if (progressPercent >= 100) {
            progressPercent = 100;
        }
    }

    private void touch() {
        // update timestamp whenever plan fields are modified
        this.updatedAt = LocalDateTime.now();
    }
}
