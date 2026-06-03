package com.mycompany.crsproject.model;

import com.mycompany.crsproject.util.ValidationUtil;

import java.io.Serializable;
import java.time.LocalDateTime;

public class RecoveryTask implements Serializable {

    private static final long serialVersionUID = 1L;

    private String description;
    private int weekStart;
    private int weekEnd;
    private RecoveryStatus status;

    private LocalDateTime completedAt;

    public RecoveryTask() {
        // default constructor kept for serialization
    }

    public RecoveryTask(String description, int weekStart, int weekEnd) {
        // validate fields through setters
        setDescription(description);
        setWeekStart(weekStart);
        setWeekEnd(weekEnd);
        // default state for new tasks
        this.status = RecoveryStatus.PLANNED;
    }

    public String getDescription() { return description; }

    public void setDescription(String description) {
        // ensure task text is meaningful
        this.description = ValidationUtil.requireNonBlank(description, "Task description");
    }

    public int getWeekStart() { return weekStart; }

    public void setWeekStart(int weekStart) {
        // basic validation to avoid invalid schedule ranges
        this.weekStart = ValidationUtil.requireMin(weekStart, 1, "weekStart");

        if (this.weekEnd > 0 && this.weekEnd < this.weekStart) {
            // prevent impossible range like weekEnd < weekStart
            throw new IllegalArgumentException("weekEnd cannot be less than weekStart");
        }
    }

    public int getWeekEnd() { return weekEnd; }

    public void setWeekEnd(int weekEnd) {
        // basic validation to avoid invalid schedule ranges
        this.weekEnd = ValidationUtil.requireMin(weekEnd, 1, "weekEnd");

        if (this.weekStart > 0 && this.weekEnd < this.weekStart) {
            // prevent impossible range like weekEnd < weekStart
            throw new IllegalArgumentException("weekEnd cannot be less than weekStart");
        }
    }

    public RecoveryStatus getStatus() { return status; }

    public void setStatus(RecoveryStatus status) {
        // status should never be null, because logic depends on it
        if (status == null) throw new IllegalArgumentException("Status cannot be null");

        this.status = status;

        if (status == RecoveryStatus.COMPLETED && completedAt == null) {
            // automatically mark completion time the first time task becomes completed
            completedAt = LocalDateTime.now();
        }
        if (status != RecoveryStatus.COMPLETED) {
            // clear completion time if task is moved back to another state
            completedAt = null;
        }
    }

    public LocalDateTime getCompletedAt() { return completedAt; }

    public void setCompletedAt(LocalDateTime completedAt) {
        // allows manual override if needed by admin/service layer
        this.completedAt = completedAt;
    }
}
