package com.example.codingagent.executor;

import com.example.codingagent.model.AgentAction;
import com.example.codingagent.tools.FileTool;
import com.example.codingagent.tools.ShellTool;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AgentExecutor {

    private final FileTool fileTool;

    private final ShellTool shellTool;

    public AgentExecutor(
            FileTool fileTool,
            ShellTool shellTool
    ) {

        this.fileTool = fileTool;
        this.shellTool = shellTool;
    }

    public String executeMany(
            List<AgentAction> actions
    ) throws Exception {

        StringBuilder result = new StringBuilder();

        for (AgentAction action : actions) {

            result.append("=== ")
                    .append(action.getType())
                    .append(" ===\n");

            result.append(
                    execute(action)
            );

            result.append("\n\n");
        }

        return result.toString();
    }

    private String execute(
            AgentAction action
    ) throws Exception {

        switch (action.getType()) {

            case "WRITE_FILE":
                return fileTool.writeFile(
                        action.getPath(),
                        action.getContent()
                );

            case "READ_FILE":
                return fileTool.readFile(
                        action.getPath()
                );

            case "LIST_FILES":
                return fileTool.listFiles(
                        action.getPath()
                );

            case "CREATE_FOLDER":
                return fileTool.createFolder(
                        action.getPath()
                );

            case "DELETE_FILE":
                return fileTool.deleteFile(
                        action.getPath()
                );

            case "RUN_COMMAND":
                return shellTool.runCommand(
                        action.getCommand()
                );

            default:
                return "Unknown action";
        }
    }
}