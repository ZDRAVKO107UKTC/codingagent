package com.example.codingagent.controller;

import com.example.codingagent.dto.AgentRequest;
import com.example.codingagent.workflow.WorkflowService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/workflows")
public class WorkflowController {

    private final WorkflowService workflowService;

    public WorkflowController(WorkflowService workflowService) {
        this.workflowService = workflowService;
    }

    @GetMapping
    public Map<String, String> getWorkflowStatus() {
        return Map.of("status", workflowService.getStatus());
    }

    @PostMapping("/start")
    public String start(@RequestBody AgentRequest request) {
        return workflowService.startWorkflow(request.prompt());
    }

    @PostMapping("/next")
    public String next() {
        return workflowService.executeNextStep();
    }

    @PostMapping("/run")
    public String runAll() {
        return workflowService.executeAllSteps();
    }

    @GetMapping("/status")
    public String status() {
        return workflowService.getStatus();
    }
}