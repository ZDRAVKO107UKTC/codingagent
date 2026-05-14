package com.example.codingagent.planner;

import com.example.codingagent.prompt.SystemPrompts;
import com.example.codingagent.workflow.WorkflowState;
import com.example.codingagent.workflow.WorkflowStep;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class PlannerService implements Planner {

    private final ChatClient chatClient;

    public PlannerService(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @Override
    public WorkflowState createPlan(String goal, String projectStructure) {
        String response = chatClient.prompt()
                .system(SystemPrompts.plannerSystem())
                .user("""
                        Goal:
                        %s

                        Current project structure:
                        %s
                        """.formatted(goal, projectStructure))
                .call()
                .content();

        WorkflowState state = new WorkflowState();
        state.setGoal(goal);

        for (String block : response.split("(?=STEP:)")) {
            block = block.trim();
            if (block.isBlank()) continue;

            int number = extractStepNumber(block);
            String description = extractDescription(block);

            if (!description.isBlank()) {
                state.getSteps().add(new WorkflowStep(number, description, false));
            }
        }

        return state;
    }

    private int extractStepNumber(String block) {
        try {
            String value = block
                    .substring(block.indexOf("STEP:") + 5, block.indexOf("DESCRIPTION:"))
                    .trim();
            return Integer.parseInt(value);
        } catch (Exception e) {
            return 0;
        }
    }

    private String extractDescription(String block) {
        int index = block.indexOf("DESCRIPTION:");
        if (index == -1) return "";
        return block.substring(index + "DESCRIPTION:".length()).trim();
    }
}
