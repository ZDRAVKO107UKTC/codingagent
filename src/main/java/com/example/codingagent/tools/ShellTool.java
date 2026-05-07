package com.example.codingagent.tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

@Component
public class ShellTool {

    @Value("${agent.workspace}")
    private String workspace;

    @Tool(description = "Run a shell command inside the coding workspace")
    public String runCommand(String command) throws Exception {
        ProcessBuilder builder = new ProcessBuilder();

        if (System.getProperty("os.name").toLowerCase().contains("win")) {
            builder.command("cmd.exe", "/c", command);
        } else {
            builder.command("bash", "-lc", command);
        }

        Path workDir = Path.of(workspace).toAbsolutePath().normalize();
        Files.createDirectories(workDir);
        builder.directory(workDir.toFile());
        builder.redirectErrorStream(true);

        Process process = builder.start();

        // Read output concurrently to prevent pipe buffer deadlock when output is large
        StringBuilder output = new StringBuilder();
        Thread reader = Thread.startVirtualThread(() -> {
            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(process.getInputStream()))) {
                br.lines().forEach(line -> output.append(line).append('\n'));
            } catch (IOException ignored) {}
        });

        boolean finished = process.waitFor(20, TimeUnit.SECONDS);
        if (!finished) {
            process.destroyForcibly();
            return "Command timed out.";
        }
        reader.join();
        return output.toString().trim();
    }
}