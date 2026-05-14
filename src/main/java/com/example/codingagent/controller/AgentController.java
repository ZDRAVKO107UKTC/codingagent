package com.example.codingagent.controller;

import com.example.codingagent.context.ProjectContextService;
import com.example.codingagent.dto.AgentHealthResponse;
import com.example.codingagent.dto.AgentRequest;
import com.example.codingagent.dto.AgentResponse;
import com.example.codingagent.memory.ConversationMemory;
import com.example.codingagent.service.AgentService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/agent")
public class AgentController {

    private final AgentService agentService;
    private final ConversationMemory memory;
    private final ProjectContextService projectContextService;
    private final String model;

    public AgentController(
            AgentService agentService,
            ConversationMemory memory,
            ProjectContextService projectContextService,
            @Value("${spring.ai.ollama.chat.model}") String model
    ) {
        this.agentService = agentService;
        this.memory = memory;
        this.projectContextService = projectContextService;
        this.model = model;
    }

    @PostMapping
    public AgentResponse run(
            @RequestBody AgentRequest request
    ) {
        if (request == null || request.prompt() == null || request.prompt().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Prompt is required.");
        }

        String reply = agentService.run(
                request.prompt()
        );

        return new AgentResponse(
                reply,
                memory.getHistory(),
                projectContextService.getWorkspacePath(),
                model
        );
    }

    @GetMapping("/health")
    public AgentHealthResponse health() {
        return new AgentHealthResponse(
                "ok",
                projectContextService.getWorkspacePath(),
                projectContextService.workspaceExists(),
                memory.size(),
                model
        );
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> handleStatusException(ResponseStatusException exception) {
        return ResponseEntity.status(exception.getStatusCode())
                .body(Map.of("error", exception.getReason() == null ? "Request failed." : exception.getReason()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleException(Exception exception) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of(
                        "error",
                        exception.getMessage() == null
                                ? "The agent request failed."
                                : exception.getMessage()
                ));
    }
}
