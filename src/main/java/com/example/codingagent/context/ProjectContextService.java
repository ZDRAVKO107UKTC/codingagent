package com.example.codingagent.context;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.*;
import java.util.stream.Collectors;

@Service
public class ProjectContextService implements ContextProvider {

    private final WorkspaceService workspaceService;

    public ProjectContextService(WorkspaceService workspaceService) {
        this.workspaceService = workspaceService;
    }

    @Override
    public String getProjectStructure() {
        Path workspace = workspaceService.getPath();
        try {
            return Files.walk(workspace, 4)
                    .map(workspace::relativize)
                    .map(Path::toString)
                    .collect(Collectors.joining("\n"));
        } catch (IOException e) {
            return "ERROR READING PROJECT STRUCTURE";
        }
    }

    @Override
    public String getWorkspacePath() {
        return workspaceService.getPathString();
    }

    @Override
    public boolean workspaceExists() {
        return workspaceService.exists();
    }
}
