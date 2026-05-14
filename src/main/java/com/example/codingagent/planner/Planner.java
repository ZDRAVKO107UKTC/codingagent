package com.example.codingagent.planner;

import com.example.codingagent.workflow.WorkflowState;

public interface Planner {
    WorkflowState createPlan(String goal, String projectStructure);
}
