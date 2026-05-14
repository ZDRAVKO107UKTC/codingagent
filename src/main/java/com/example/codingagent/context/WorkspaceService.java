package com.example.codingagent.context;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.*;
import java.util.concurrent.atomic.AtomicReference;

@Service
public class WorkspaceService {

    private final AtomicReference<Path> workspace;

    public WorkspaceService(@Value("${agent.workspace}") String workspace) {
        Path path = Paths.get(workspace).toAbsolutePath().normalize();
        ensureExists(path);
        this.workspace = new AtomicReference<>(path);
    }

    public Path getPath() {
        return workspace.get();
    }

    public String getPathString() {
        return workspace.get().toString();
    }

    public boolean exists() {
        Path p = workspace.get();
        return Files.exists(p) && Files.isDirectory(p);
    }

    public void setPath(String newPath) {
        if (newPath == null || newPath.isBlank()) {
            throw new IllegalArgumentException("Path cannot be empty");
        }
        Path path = Paths.get(newPath).toAbsolutePath().normalize();
        ensureExists(path);
        workspace.set(path);
    }

    private void ensureExists(Path path) {
        try {
            Files.createDirectories(path);
        } catch (IOException e) {
            throw new RuntimeException("Cannot create workspace directory: " + e.getMessage());
        }
    }
}
