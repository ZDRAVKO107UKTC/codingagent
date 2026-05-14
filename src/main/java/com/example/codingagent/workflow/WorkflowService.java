package com.example.codingagent.workflow;

import com.example.codingagent.context.ContextProvider;
import com.example.codingagent.executor.ActionExecutor;
import com.example.codingagent.memory.MemoryStore;
import com.example.codingagent.model.AgentAction;
import com.example.codingagent.parser.ActionParser;
import com.example.codingagent.planner.Planner;
import com.example.codingagent.prompt.SystemPrompts;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WorkflowService {

    private final ChatClient chatClient;
    private final Planner planner;
    private final ContextProvider contextProvider;
    private final WorkflowMemory workflowMemory;
    private final ActionParser parser;
    private final ActionExecutor executor;
    private final MemoryStore memory;

    public WorkflowService(
            ChatClient.Builder builder,
            Planner planner,
            ContextProvider contextProvider,
            WorkflowMemory workflowMemory,
            ActionParser parser,
            ActionExecutor executor,
            MemoryStore memory
    ) {
        this.chatClient = builder.build();
        this.planner = planner;
        this.contextProvider = contextProvider;
        this.workflowMemory = workflowMemory;
        this.parser = parser;
        this.executor = executor;
        this.memory = memory;
    }

    public String startWorkflow(String goal) {
        WorkflowState workflow = planner.createPlan(goal, contextProvider.getProjectStructure());
        workflowMemory.setCurrentWorkflow(workflow);
        return describeWorkflow(workflow);
    }

    public String executeNextStep() {
        WorkflowState workflow = workflowMemory.getCurrentWorkflow();

        if (workflow == null) return "No active workflow.";
        if (workflow.isFinished()) return "Workflow already finished.";

        WorkflowStep step = workflow.getCurrentStep();

        String aiResponse = chatClient.prompt()
                .system(SystemPrompts.workflowExecutionSystem())
                .user("""
                        Goal:
                        %s

                        Current step:
                        %s

                        Current project structure:
                        %s

                        Memory:
                        %s
                        """.formatted(
                        workflow.getGoal(),
                        step.getDescription(),
                        contextProvider.getProjectStructure(),
                        memory.getContext()
                ))
                .call()
                .content();

        List<AgentAction> actions = parser.parse(aiResponse);

        if (actions.isEmpty()) {
            return "No valid actions.\n\nAI RESPONSE:\n" + aiResponse;
        }

        var executionResult = executor.execute(actions);
        String result = executionResult.getOutput();

        if (executionResult.isFailed()) {
            String fixResult = attemptFix(workflow.getGoal(), step.getDescription(), result);
            result = result + "\n\n=== AUTO FIX ATTEMPT ===\n" + fixResult;
        }

        memory.add("WORKFLOW STEP: " + step.getDescription());
        memory.add("AI: " + aiResponse);
        memory.add("RESULT: " + result);

        workflow.completeCurrentStep();

        return "Step completed:\n%s\n\nResult:\n%s".formatted(step.getDescription(), result);
    }

    public String executeAllSteps() {
        StringBuilder result = new StringBuilder();
        while (workflowMemory.hasWorkflow() && !workflowMemory.getCurrentWorkflow().isFinished()) {
            result.append(executeNextStep()).append("\n\n");
        }
        return result.toString();
    }

    public String getStatus() {
        WorkflowState workflow = workflowMemory.getCurrentWorkflow();
        return workflow == null ? "No active workflow." : describeWorkflow(workflow);
    }

    private String describeWorkflow(WorkflowState workflow) {
        StringBuilder sb = new StringBuilder();
        sb.append("Goal: ").append(workflow.getGoal()).append("\n\n");
        for (WorkflowStep step : workflow.getSteps()) {
            sb.append(step.isCompleted() ? "[x] " : "[ ] ")
                    .append(step.getStepNumber()).append(". ")
                    .append(step.getDescription()).append("\n");
        }
        return sb.toString();
    }

    private String attemptFix(String goal, String currentStep, String errorOutput) {
        String aiResponse = chatClient.prompt()
                .system(SystemPrompts.workflowFixSystem())
                .user("""
                        Goal:
                        %s

                        Failed step:
                        %s

                        Project structure:
                        %s

                        Error output:
                        %s

                        Memory:
                        %s
                        """.formatted(
                        goal,
                        currentStep,
                        contextProvider.getProjectStructure(),
                        errorOutput,
                        memory.getContext()
                ))
                .call()
                .content();

        List<AgentAction> fixActions = parser.parse(aiResponse);

        if (fixActions.isEmpty()) {
            return "No valid fix actions.\n\nAI RESPONSE:\n" + aiResponse;
        }

        var fixResult = executor.execute(fixActions);
        memory.add("AUTO_FIX_AI: " + aiResponse);
        memory.add("AUTO_FIX_RESULT: " + fixResult.getOutput());
        return fixResult.getOutput();
    }
}
