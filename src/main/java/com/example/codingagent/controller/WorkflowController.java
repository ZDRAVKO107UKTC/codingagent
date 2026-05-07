package com.example.codingagent.controller;

import com.example.codingagent.dto.AgentRequest;
import com.example.codingagent.workflow.WorkflowService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/workflow")
public class WorkflowController {

    private final WorkflowService workflowService;

    public WorkflowController(WorkflowService workflowService) {
        this.workflowService = workflowService;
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