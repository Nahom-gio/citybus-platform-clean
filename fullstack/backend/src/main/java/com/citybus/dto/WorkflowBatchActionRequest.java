package com.citybus.dto;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public class WorkflowBatchActionRequest {
    @NotEmpty
    private List<Long> taskIds;
    private String action;
    private String comment;

    public List<Long> getTaskIds() {
        return taskIds;
    }

    public void setTaskIds(List<Long> taskIds) {
        this.taskIds = taskIds;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}
