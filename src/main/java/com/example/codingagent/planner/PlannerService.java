package com.example.codingagent.planner;

import com.example.codingagent.workflow.WorkflowState;
import com.example.codingagent.workflow.WorkflowStep;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class PlannerService {

    private final ChatClient chatClient;

    public PlannerService(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    public WorkflowState createPlan(String goal, String projectStructure) {

        String response = chatClient.prompt()
                .system("""
                        You are a software planning agent.

                        Create a step-by-step implementation plan.

                        Respond ONLY like this:

                        STEP:1
                        DESCRIPTION:Create project folders

                        STEP:2
                        DESCRIPTION:Create pom.xml

                        STEP:3
                        DESCRIPTION:Create source files

                        Rules:
                        - No markdown
                        - No explanations
                        - Maximum 8 steps
                        """)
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

        String[] blocks = response.split("(?=STEP:)");

        for (String block : blocks) {
            block = block.trim();

            if (block.isBlank()) {
                continue;
            }

            int number = extractStepNumber(block);
            String description = extractDescription(block);

            if (!description.isBlank()) {
                state.getSteps().add(
                        new WorkflowStep(number, description)
                );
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
        }
        catch (Exception e) {
            return 0;
        }
    }

    private String extractDescription(String block) {
        int index = block.indexOf("DESCRIPTION:");

        if (index == -1) {
            return "";
        }

        return block.substring(index + "DESCRIPTION:".length()).trim();
    }
}