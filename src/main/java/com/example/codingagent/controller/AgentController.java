package com.example.codingagent.controller;

import com.example.codingagent.dto.AgentRequest;
import com.example.codingagent.service.AgentService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/agent")
public class AgentController {

    private final AgentService agentService;

    public AgentController(
            AgentService agentService
    ) {
        this.agentService = agentService;
    }

    @PostMapping
    public String run(
            @RequestBody AgentRequest request
    ) throws Exception {

        return agentService.run(
                request.prompt()
        );
    }
}