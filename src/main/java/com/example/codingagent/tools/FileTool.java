package com.example.codingagent.tools;

import com.example.codingagent.context.WorkspaceService;
import com.example.codingagent.model.ActionType;
import com.example.codingagent.model.AgentAction;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.*;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class FileTool implements AgentTool {

    private final WorkspaceService workspaceService;

    public FileTool(WorkspaceService workspaceService) {
        this.workspaceService = workspaceService;
    }

    @Override
    public Set<ActionType> supportedTypes() {
        return EnumSet.complementOf(EnumSet.of(ActionType.RUN_COMMAND));
    }

    @Override
    public String execute(AgentAction action) {
        return switch (action.type()) {
            case WRITE_FILE    -> writeFile(action.path(), action.content());
            case APPEND_FILE   -> appendFile(action.path(), action.content());
            case READ_FILE     -> readFile(action.path());
            case LIST_FILES    -> listFiles(action.path());
            case CREATE_FOLDER -> createFolder(action.path());
            case DELETE_FILE   -> deleteFile(action.path());
            case DELETE_FOLDER -> deleteDirectory(action.path());
            case MOVE_FILE     -> moveFile(action.source(), action.destination());
            case COPY_FILE     -> copyFile(action.source(), action.destination());
            case SEARCH_FILES  -> searchInFiles(action.path(), action.query());
            default            -> "FileTool does not handle: " + action.type();
        };
    }

    private Path resolveSafe(String path) {
        Path workspace = workspaceService.getPath();
        Path resolved = workspace.resolve(path).normalize();
        if (!resolved.startsWith(workspace)) {
            throw new RuntimeException("Access denied: path escapes workspace");
        }
        return resolved;
    }

    @Tool(description = "Write or overwrite a file with the given content")
    public String writeFile(String path, String content) {
        try {
            Path file = resolveSafe(path);
            Files.createDirectories(file.getParent());
            Files.writeString(file, content, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            return "Written: " + path;
        } catch (Exception e) {
            return "ERROR: " + e.getMessage();
        }
    }

    @Tool(description = "Append content to an existing file, creating it if absent")
    public String appendFile(String path, String content) {
        try {
            Path file = resolveSafe(path);
            Files.createDirectories(file.getParent());
            Files.writeString(file, content, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            return "Appended to: " + path;
        } catch (Exception e) {
            return "ERROR: " + e.getMessage();
        }
    }

    @Tool(description = "Read and return the full contents of a file")
    public String readFile(String path) {
        try {
            return Files.readString(resolveSafe(path));
        } catch (Exception e) {
            return "ERROR: " + e.getMessage();
        }
    }

    @Tool(description = "List files under a directory up to 4 levels deep")
    public String listFiles(String path) {
        try {
            Path dir = resolveSafe(path);
            Path workspace = workspaceService.getPath();
            return Files.walk(dir, 4)
                    .map(workspace::relativize)
                    .map(Path::toString)
                    .collect(Collectors.joining("\n"));
        } catch (Exception e) {
            return "ERROR: " + e.getMessage();
        }
    }

    @Tool(description = "Create a directory and any missing parent directories")
    public String createFolder(String path) {
        try {
            Files.createDirectories(resolveSafe(path));
            return "Folder created: " + path;
        } catch (Exception e) {
            return "ERROR: " + e.getMessage();
        }
    }

    @Tool(description = "Delete a single file")
    public String deleteFile(String path) {
        try {
            Files.deleteIfExists(resolveSafe(path));
            return "Deleted: " + path;
        } catch (Exception e) {
            return "ERROR: " + e.getMessage();
        }
    }

    @Tool(description = "Recursively delete a directory and all its contents")
    public String deleteDirectory(String path) {
        try {
            Path dir = resolveSafe(path);
            if (!Files.exists(dir)) {
                return "Nothing to delete: '" + path + "' does not exist in the workspace";
            }
            if (!Files.isDirectory(dir)) {
                return "ERROR: '" + path + "' is a file, not a directory — use DELETE_FILE instead";
            }
            Files.walk(dir)
                    .sorted(Comparator.reverseOrder())
                    .forEach(p -> {
                        try {
                            Files.delete(p);
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                    });
            return "Deleted directory: " + path;
        } catch (Exception e) {
            return "ERROR: " + e.getMessage();
        }
    }

    @Tool(description = "Move or rename a file or directory")
    public String moveFile(String source, String destination) {
        try {
            Path src  = resolveSafe(source);
            Path dest = resolveSafe(destination);
            Files.createDirectories(dest.getParent());
            Files.move(src, dest, StandardCopyOption.REPLACE_EXISTING);
            return "Moved: " + source + " -> " + destination;
        } catch (Exception e) {
            return "ERROR: " + e.getMessage();
        }
    }

    @Tool(description = "Copy a file to a new location")
    public String copyFile(String source, String destination) {
        try {
            Path src  = resolveSafe(source);
            Path dest = resolveSafe(destination);
            Files.createDirectories(dest.getParent());
            Files.copy(src, dest, StandardCopyOption.REPLACE_EXISTING);
            return "Copied: " + source + " -> " + destination;
        } catch (Exception e) {
            return "ERROR: " + e.getMessage();
        }
    }

    @Tool(description = "Search for files containing a given text query under a directory")
    public String searchInFiles(String path, String query) {
        try {
            Path dir = resolveSafe(path);
            Path workspace = workspaceService.getPath();
            StringBuilder result = new StringBuilder();
            Files.walk(dir)
                    .filter(Files::isRegularFile)
                    .forEach(file -> {
                        try {
                            if (Files.readString(file).contains(query)) {
                                result.append(workspace.relativize(file)).append("\n");
                            }
                        } catch (IOException ignored) {
                        }
                    });
            return result.isEmpty() ? "No matches found for: " + query : result.toString().trim();
        } catch (Exception e) {
            return "ERROR: " + e.getMessage();
        }
    }
}
