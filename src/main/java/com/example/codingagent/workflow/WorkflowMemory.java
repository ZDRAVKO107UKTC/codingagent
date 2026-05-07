package com.example.codingagent.workflow;

import org.springframework.stereotype.Component;

@Component
public class WorkflowMemory {

    private WorkflowState currentWorkflow;

    public WorkflowState getCurrentWorkflow() {
        return currentWorkflow;
    }

    public void setCurrentWorkflow(WorkflowState currentWorkflow) {
        this.currentWorkflow = currentWorkflow;
    }

    public void clear() {
        this.currentWorkflow = null;
    }

    public boolean hasWorkflow() {
        return currentWorkflow != null;
    }
}