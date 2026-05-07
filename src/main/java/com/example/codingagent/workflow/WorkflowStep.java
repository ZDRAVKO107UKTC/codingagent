package com.example.codingagent.workflow;

public class WorkflowStep {

    private int stepNumber;
    private String description;
    private boolean completed;

    public WorkflowStep() {}

    public WorkflowStep(int stepNumber, String description) {
        this.stepNumber = stepNumber;
        this.description = description;
        this.completed = false;
    }

    public int getStepNumber() {
        return stepNumber;
    }

    public void setStepNumber(int stepNumber) {
        this.stepNumber = stepNumber;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }
}