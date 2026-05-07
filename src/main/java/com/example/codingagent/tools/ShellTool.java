package com.example.codingagent.tools;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

@Component
public class ShellTool {

    private final Path workspacePath;

    public ShellTool(@Value("${agent.workspace}") String workspace) {
        this.workspacePath = Path.of(workspace).toAbsolutePath().normalize();
    }

    public String runCommand(String command) {

        try {
            ProcessBuilder builder = new ProcessBuilder();

            if (System.getProperty("os.name").toLowerCase().contains("win")) {
                builder.command("cmd.exe", "/c", command);
            } else {
                builder.command("bash", "-lc", command);
            }

            builder.directory(workspacePath.toFile());
            builder.redirectErrorStream(true);

            Process process = builder.start();

            boolean finished = process.waitFor(60, TimeUnit.SECONDS);

            if (!finished) {
                process.destroyForcibly();
                return "EXIT_CODE:-1\nOUTPUT:\nCommand timed out.";
            }

            String output;

            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream())
            )) {
                output = String.join("\n", reader.lines().toList());
            }

            return "EXIT_CODE:" + process.exitValue() + "\nOUTPUT:\n" + output;

        } catch (Exception e) {
            return "EXIT_CODE:-1\nOUTPUT:\n" + e.getMessage();
        }
    }
}