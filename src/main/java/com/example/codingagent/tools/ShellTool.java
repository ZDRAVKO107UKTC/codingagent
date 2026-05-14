package com.example.codingagent.tools;

import com.example.codingagent.context.WorkspaceService;
import com.example.codingagent.model.ActionType;
import com.example.codingagent.model.AgentAction;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.EnumSet;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Component
public class ShellTool implements AgentTool {

    private final WorkspaceService workspaceService;

    public ShellTool(WorkspaceService workspaceService) {
        this.workspaceService = workspaceService;
    }

    @Override
    public Set<ActionType> supportedTypes() {
        return EnumSet.of(ActionType.RUN_COMMAND);
    }

    @Override
    public String execute(AgentAction action) {
        return runCommand(action.command());
    }

    @Tool(description = "Run a shell command in the workspace directory and return its output")
    public String runCommand(String command) {
        try {
            ProcessBuilder builder = new ProcessBuilder();

            if (System.getProperty("os.name").toLowerCase().contains("win")) {
                builder.command("cmd.exe", "/c", command);
            } else {
                builder.command("bash", "-lc", command);
            }

            builder.directory(workspaceService.getPath().toFile());
            builder.redirectErrorStream(true);

            Process process = builder.start();
            boolean finished = process.waitFor(60, TimeUnit.SECONDS);

            if (!finished) {
                process.destroyForcibly();
                return "EXIT_CODE:-1\nOUTPUT:\nCommand timed out.";
            }

            String output;
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()))) {
                output = String.join("\n", reader.lines().toList());
            }

            return "EXIT_CODE:" + process.exitValue() + "\nOUTPUT:\n" + output;

        } catch (Exception e) {
            return "EXIT_CODE:-1\nOUTPUT:\n" + e.getMessage();
        }
    }
}
