package com.example.codingagent.tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.*;
import java.util.stream.Collectors;

@Component
public class FileTool {

    private final Path workspacePath;

    public FileTool(@Value("${agent.workspace}") String workspace) {

        this.workspacePath = Paths.get(workspace)
                .toAbsolutePath()
                .normalize();

        try {
            Files.createDirectories(workspacePath);
        }
        catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private Path resolveSafe(String path) {

        Path resolved = workspacePath.resolve(path)
                .normalize();

        if (!resolved.startsWith(workspacePath)) {
            throw new RuntimeException("Access denied");
        }

        return resolved;
    }

    @Tool(description = "Write file")
    public String writeFile(String path, String content) {

        try {

            Path file = resolveSafe(path);

            Files.createDirectories(file.getParent());

            Files.writeString(
                    file,
                    content,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING
            );

            return "Written: " + path;

        }
        catch (Exception e) {
            return "ERROR: " + e.getMessage();
        }
    }

    @Tool(description = "Read file")
    public String readFile(String path) {

        try {

            Path file = resolveSafe(path);

            return Files.readString(file);

        }
        catch (Exception e) {
            return "ERROR: " + e.getMessage();
        }
    }

    @Tool(description = "List files")
    public String listFiles(String path) {

        try {

            Path dir = resolveSafe(path);

            return Files.walk(dir, 4)
                    .map(workspacePath::relativize)
                    .map(Path::toString)
                    .collect(Collectors.joining("\n"));

        }
        catch (Exception e) {
            return "ERROR: " + e.getMessage();
        }
    }

    @Tool(description = "Create folder")
    public String createFolder(String path) {

        try {

            Path dir = resolveSafe(path);

            Files.createDirectories(dir);

            return "Folder created: " + path;

        }
        catch (Exception e) {
            return "ERROR: " + e.getMessage();
        }
    }

    @Tool(description = "Delete file")
    public String deleteFile(String path) {

        try {

            Path file = resolveSafe(path);

            Files.deleteIfExists(file);

            return "Deleted: " + path;

        }
        catch (Exception e) {
            return "ERROR: " + e.getMessage();
        }
    }
}