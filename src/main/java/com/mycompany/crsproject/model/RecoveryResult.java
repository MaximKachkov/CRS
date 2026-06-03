package com.mycompany.crsproject.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class RecoveryResult implements Serializable {

    private static final long serialVersionUID = 1L;

    private GradeScale finalGrade;
    private List<AssessmentComponentResult> updatedComponentResults = new ArrayList<>();

    private String recordedByRoleCode;
    private LocalDateTime recordedAt;

    public RecoveryResult() {
        // default constructor kept for serialization
    }

    public RecoveryResult(GradeScale finalGrade,
                          List<AssessmentComponentResult> updatedComponentResults,
                          String recordedByRoleCode,
                          LocalDateTime recordedAt) {
        // store final outcome after recovery plan completion
        this.finalGrade = finalGrade;
        this.updatedComponentResults = updatedComponentResults == null ? new ArrayList<>() : updatedComponentResults;
        this.recordedByRoleCode = recordedByRoleCode;
        this.recordedAt = recordedAt;
    }

    public GradeScale getFinalGrade() { return finalGrade; }
    public void setFinalGrade(GradeScale finalGrade) { this.finalGrade = finalGrade; }

    public List<AssessmentComponentResult> getUpdatedComponentResults() { return updatedComponentResults; }
    public void setUpdatedComponentResults(List<AssessmentComponentResult> updatedComponentResults) {
        // keep list always non-null for stability
        this.updatedComponentResults = updatedComponentResults == null ? new ArrayList<>() : updatedComponentResults;
    }

    public String getRecordedByRoleCode() { return recordedByRoleCode; }
    public void setRecordedByRoleCode(String recordedByRoleCode) { this.recordedByRoleCode = recordedByRoleCode; }

    public LocalDateTime getRecordedAt() { return recordedAt; }
    public void setRecordedAt(LocalDateTime recordedAt) { this.recordedAt = recordedAt; }
}
