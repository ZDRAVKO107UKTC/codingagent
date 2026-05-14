package com.example.codingagent.controller;

import com.example.codingagent.context.WorkspaceService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/workspace")
public class WorkspaceController {

    private final WorkspaceService workspaceService;

    public WorkspaceController(WorkspaceService workspaceService) {
        this.workspaceService = workspaceService;
    }

    @GetMapping
    public Map<String, Object> getWorkspace() {
        return Map.of(
                "path", workspaceService.getPathString(),
                "exists", workspaceService.exists()
        );
    }

    @PostMapping
    public Map<String, String> setWorkspace(@RequestBody Map<String, String> body) {
        String path = body.get("path");
        if (path == null || path.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "path is required");
        }
        workspaceService.setPath(path);
        return Map.of("path", workspaceService.getPathString(), "message", "Workspace updated");
    }
}
