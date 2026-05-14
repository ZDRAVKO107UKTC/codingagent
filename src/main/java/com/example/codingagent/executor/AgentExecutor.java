package com.example.codingagent.executor;

import com.example.codingagent.model.AgentAction;
import com.example.codingagent.model.ExecutionResult;
import com.example.codingagent.tools.ToolRegistry;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AgentExecutor implements ActionExecutor {

    private final ToolRegistry toolRegistry;

    public AgentExecutor(ToolRegistry toolRegistry) {
        this.toolRegistry = toolRegistry;
    }

    @Override
    public ExecutionResult execute(List<AgentAction> actions) {
        StringBuilder result = new StringBuilder();
        boolean failed = false;

        for (AgentAction action : actions) {
            result.append("=== ").append(action.type()).append(" ===\n");
            String output = dispatch(action);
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

    private String dispatch(AgentAction action) {
        return toolRegistry.findTool(action.type())
                .map(tool -> tool.execute(action))
                .orElse("No tool registered for action: " + action.type());
    }
}
