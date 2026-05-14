package com.example.codingagent.controller;

import com.example.codingagent.context.ContextProvider;
import com.example.codingagent.dto.AgentHealthResponse;
import com.example.codingagent.dto.AgentRequest;
import com.example.codingagent.dto.AgentResponse;
import com.example.codingagent.memory.MemoryStore;
import com.example.codingagent.service.Agent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/agent")
public class AgentController {

    private final Agent agent;
    private final MemoryStore memory;
    private final ContextProvider contextProvider;
    private final String model;

    public AgentController(
            Agent agent,
            MemoryStore memory,
            ContextProvider contextProvider,
            @Value("${spring.ai.ollama.chat.model}") String model
    ) {
        this.agent = agent;
        this.memory = memory;
        this.contextProvider = contextProvider;
        this.model = model;
    }

    @PostMapping
    public AgentResponse run(@RequestBody AgentRequest request) {
        if (request == null || request.prompt() == null || request.prompt().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Prompt is required.");
        }
        String reply = agent.run(request.prompt());
        return new AgentResponse(reply, memory.getHistory(), contextProvider.getWorkspacePath(), model);
    }

    @GetMapping("/health")
    public AgentHealthResponse health() {
        return new AgentHealthResponse(
                "ok",
                contextProvider.getWorkspacePath(),
                contextProvider.workspaceExists(),
                memory.size(),
                model
        );
    }
}
