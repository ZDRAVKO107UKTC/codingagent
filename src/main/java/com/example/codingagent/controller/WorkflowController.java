package com.example.codingagent.controller;

import com.example.codingagent.dto.AgentRequest;
import com.example.codingagent.workflow.WorkflowService;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/workflows")
public class WorkflowController {

    private final WorkflowService workflowService;

    public WorkflowController(WorkflowService workflowService) {
        this.workflowService = workflowService;
    }

    @GetMapping
    public List<Map<String, Object>> getWorkflows() {
        // Return a list of available workflows
        List<Map<String, Object>> workflows = new ArrayList<>();
        
        Map<String, Object> demoWorkflow = new HashMap<>();
        demoWorkflow.put("id", "demo-workflow");
        demoWorkflow.put("name", "Demo Workflow");
        demoWorkflow.put("description", "A demonstration workflow for testing purposes");
        workflows.add(demoWorkflow);
        
        return workflows;
    }

    @PostMapping("/start")
    public String start(@RequestBody AgentRequest request) {
        return workflowService.startWorkflow(request.prompt());
    }

    @PostMapping("/next")
    public String next() throws Exception {
        return workflowService.executeNextStep();
    }

    @PostMapping("/run")
    public String runAll() throws Exception {
        return workflowService.executeAllSteps();
    }

    @GetMapping("/status")
    public String status() {
        return workflowService.getStatus();
    }
}