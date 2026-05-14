package com.example.codingagent.context;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.*;
import java.util.stream.Collectors;

@Service
public class ProjectContextService {

    private final Path workspace;

    public ProjectContextService(
            @Value("${agent.workspace}") String workspace
    ) {

        this.workspace = Paths.get(workspace)
                .toAbsolutePath()
                .normalize();
    }

    public String getProjectStructure() {

        try {

            return Files.walk(workspace, 4)
                    .map(workspace::relativize)
                    .map(Path::toString)
                    .collect(Collectors.joining("\n"));

        }
        catch (IOException e) {

            return "ERROR READING PROJECT STRUCTURE";
        }
    }

    public String getWorkspacePath() {
        return workspace.toString();
    }

    public boolean workspaceExists() {
        return Files.exists(workspace) && Files.isDirectory(workspace);
    }
}
