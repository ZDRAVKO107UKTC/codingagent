package com.example.codingagent.workflow;

import java.util.ArrayList;
import java.util.List;

public class WorkflowState {

    private String goal;
    private final List<WorkflowStep> steps = new ArrayList<>();
    private int currentStepIndex = 0;

    public String getGoal() {
        return goal;
    }

    public void setGoal(String goal) {
        this.goal = goal;
    }

    public List<WorkflowStep> getSteps() {
        return steps;
    }

    public int getCurrentStepIndex() {
        return currentStepIndex;
    }

    public WorkflowStep getCurrentStep() {
        if (currentStepIndex >= steps.size()) {
            return null;
        }

        return steps.get(currentStepIndex);
    }

    public void completeCurrentStep() {
        WorkflowStep step = getCurrentStep();

        if (step != null) {
            step.setCompleted(true);
            currentStepIndex++;
        }
    }

    public boolean isFinished() {
        return currentStepIndex >= steps.size();
    }
}