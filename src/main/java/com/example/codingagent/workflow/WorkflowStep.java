package com.example.codingagent.workflow;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class WorkflowStep {
    private int stepNumber;
    private String description;
    private boolean completed;
}
