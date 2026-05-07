package com.example.codingagent.executor;

import com.example.codingagent.model.AgentAction;
import com.example.codingagent.model.ExecutionResult;
import com.example.codingagent.tools.FileTool;
import com.example.codingagent.tools.ShellTool;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AgentExecutor {

    private final FileTool fileTool;
    private final ShellTool shellTool;

    public AgentExecutor(FileTool fileTool, ShellTool shellTool) {
        this.fileTool = fileTool;
        this.shellTool = shellTool;
    }

    public ExecutionResult executeMany(List<AgentAction> actions) {

        StringBuilder result = new StringBuilder();
        boolean failed = false;

        for (AgentAction action : actions) {

            result.append("=== ")
                    .append(action.getType())
                    .append(" ===\n");

            String output = execute(action);

            result.append(output).append("\n\n");

            if (output.contains("EXIT_CODE:") && !output.contains("EXIT_CODE:0")) {
                failed = true;
            }

            if (output.startsWith("ERROR:")) {
                failed = true;
            }
        }

        return new ExecutionResult(result.toString(), failed);
    }

    private String execute(AgentAction action) {

        return switch (action.getType()) {

            case "WRITE_FILE" -> fileTool.writeFile(
                    action.getPath(),
                    action.getContent()
            );

            case "READ_FILE" -> fileTool.readFile(
                    action.getPath()
            );

            case "LIST_FILES" -> fileTool.listFiles(
                    action.getPath()
            );

            case "CREATE_FOLDER" -> fileTool.createFolder(
                    action.getPath()
            );

            case "DELETE_FILE" -> fileTool.deleteFile(
                    action.getPath()
            );

            case "RUN_COMMAND" -> shellTool.runCommand(
                    action.getCommand()
            );

            default -> "Unknown action";
        };
    }
}