package com.example.codingagent.workflow;

import com.example.codingagent.context.ProjectContextService;
import com.example.codingagent.executor.AgentExecutor;
import com.example.codingagent.memory.ConversationMemory;
import com.example.codingagent.model.AgentAction;
import com.example.codingagent.parser.CommandParser;
import com.example.codingagent.planner.PlannerService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WorkflowService {

    private final ChatClient chatClient;
    private final PlannerService plannerService;
    private final ProjectContextService projectContextService;
    private final WorkflowMemory workflowMemory;
    private final CommandParser parser;
    private final AgentExecutor executor;
    private final ConversationMemory memory;

    public WorkflowService(
            ChatClient.Builder builder,
            PlannerService plannerService,
            ProjectContextService projectContextService,
            WorkflowMemory workflowMemory,
            CommandParser parser,
            AgentExecutor executor,
            ConversationMemory memory
    ) {
        this.chatClient = builder.build();
        this.plannerService = plannerService;
        this.projectContextService = projectContextService;
        this.workflowMemory = workflowMemory;
        this.parser = parser;
        this.executor = executor;
        this.memory = memory;
    }

    public String startWorkflow(String goal) {

        WorkflowState workflow = plannerService.createPlan(
                goal,
                projectContextService.getProjectStructure()
        );

        workflowMemory.setCurrentWorkflow(workflow);

        return describeWorkflow(workflow);
    }

    public String executeNextStep() throws Exception {

        WorkflowState workflow = workflowMemory.getCurrentWorkflow();

        if (workflow == null) {
            return "No active workflow.";
        }

        if (workflow.isFinished()) {
            return "Workflow already finished.";
        }

        WorkflowStep step = workflow.getCurrentStep();

        String aiResponse = chatClient.prompt()
                .system("""
                        You are a coding execution agent.

                        Convert the current workflow step into executable actions.

                        Respond ONLY using:

                        ACTION:
                        TYPE:WRITE_FILE
                        PATH:projects/demo/Main.java
                        CONTENT:
                        code

                        ACTION:
                        TYPE:RUN_COMMAND
                        COMMAND:mvn test

                        ACTION:
                        TYPE:CREATE_FOLDER
                        PATH:projects/demo

                        ACTION:
                        TYPE:LIST_FILES
                        PATH:projects/demo

                        Rules:
                        - No markdown
                        - No explanations
                        - Relative paths only
                        - Use projects/
                        """)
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
                        projectContextService.getProjectStructure(),
                        memory.getContext()
                ))
                .call()
                .content();

        List<AgentAction> actions = parser.parseMany(aiResponse);

        if (actions.isEmpty()) {
            return "No valid actions.\n\nAI RESPONSE:\n" + aiResponse;
        }

        var executionResult = executor.executeMany(actions);
        String result = executionResult.getOutput();

        if (executionResult.isFailed()) {
            String fixResult = attemptFix(
                    workflow.getGoal(),
                    step.getDescription(),
                    result
            );

            result = result + "\n\n=== AUTO FIX ATTEMPT ===\n" + fixResult;
        }
        memory.add("WORKFLOW STEP: " + step.getDescription());
        memory.add("AI: " + aiResponse);
        memory.add("RESULT: " + result);

        workflow.completeCurrentStep();

        return """
                Step completed:
                %s

                Result:
                %s
                """.formatted(step.getDescription(), result);
    }

    public String executeAllSteps() throws Exception {

        StringBuilder result = new StringBuilder();

        while (
                workflowMemory.hasWorkflow()
                        && !workflowMemory.getCurrentWorkflow().isFinished()
        ) {
            result.append(executeNextStep())
                    .append("\n\n");
        }

        return result.toString();
    }

    public String getStatus() {

        WorkflowState workflow = workflowMemory.getCurrentWorkflow();

        if (workflow == null) {
            return "No active workflow.";
        }

        return describeWorkflow(workflow);
    }

    private String describeWorkflow(WorkflowState workflow) {

        StringBuilder builder = new StringBuilder();

        builder.append("Goal: ")
                .append(workflow.getGoal())
                .append("\n\n");

        for (WorkflowStep step : workflow.getSteps()) {
            builder.append(step.isCompleted() ? "[x] " : "[ ] ")
                    .append(step.getStepNumber())
                    .append(". ")
                    .append(step.getDescription())
                    .append("\n");
        }

        return builder.toString();
    }
    private String attemptFix(
            String goal,
            String currentStep,
            String errorOutput
    ) {

        String aiResponse = chatClient.prompt()
                .system("""
                    You are a Java/Spring debugging agent.

                    Analyze the error and generate corrective actions.

                    Respond ONLY using:

                    ACTION:
                    TYPE:WRITE_FILE
                    PATH:projects/demo/File.java
                    CONTENT:
                    fixed code

                    ACTION:
                    TYPE:RUN_COMMAND
                    COMMAND:mvn test

                    Rules:
                    - No markdown
                    - No explanations
                    - Use relative paths only
                    - Use projects/
                    """)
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
                        projectContextService.getProjectStructure(),
                        errorOutput,
                        memory.getContext()
                ))
                .call()
                .content();

        List<AgentAction> fixActions = parser.parseMany(aiResponse);

        if (fixActions.isEmpty()) {
            return "No valid fix actions.\n\nAI RESPONSE:\n" + aiResponse;
        }

        var fixExecution = executor.executeMany(fixActions);

        memory.add("AUTO_FIX_AI: " + aiResponse);
        memory.add("AUTO_FIX_RESULT: " + fixExecution.getOutput());

        return fixExecution.getOutput();
    }

}
