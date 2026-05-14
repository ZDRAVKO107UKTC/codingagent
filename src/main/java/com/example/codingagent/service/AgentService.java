package com.example.codingagent.service;

import com.example.codingagent.context.ContextProvider;
import com.example.codingagent.executor.ActionExecutor;
import com.example.codingagent.memory.MemoryStore;
import com.example.codingagent.model.ActionType;
import com.example.codingagent.model.AgentAction;
import com.example.codingagent.parser.ActionParser;
import com.example.codingagent.prompt.SystemPrompts;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class AgentService implements Agent {

    private static final int MAX_ITERATIONS = 10;

    private final ChatClient chatClient;
    private final ActionParser parser;
    private final ActionExecutor executor;
    private final MemoryStore memory;
    private final ContextProvider contextProvider;

    public AgentService(
            ChatClient.Builder builder,
            ActionParser parser,
            ActionExecutor executor,
            MemoryStore memory,
            ContextProvider contextProvider
    ) {
        this.chatClient = builder.build();
        this.parser = parser;
        this.executor = executor;
        this.memory = memory;
        this.contextProvider = contextProvider;
    }

    /**
     * ReAct loop: explore → write all layers → compile/test → fix.
     * Keeps iterating until a RUN_COMMAND succeeds or MAX_ITERATIONS is reached.
     * A text-only AI response mid-loop means the model stalled; push it to continue.
     */
    @Override
    public String run(String input) {
        memory.add("USER: " + input);
        log.info("Agent task: {}", input);

        StringBuilder fullOutput = new StringBuilder();
        String currentMessage = input;
        int stallCount = 0;

        for (int iteration = 0; iteration < MAX_ITERATIONS; iteration++) {
            log.info("Agent iteration {}/{}", iteration + 1, MAX_ITERATIONS);

            String aiResponse = chatClient.prompt()
                    .system(SystemPrompts.agentSystem(
                            contextProvider.getProjectStructure(),
                            memory.getContext()
                    ))
                    .user(currentMessage)
                    .call()
                    .content();

            memory.add("AI: " + aiResponse);

            String reasoning = cleanReasoning(aiResponse);
            if (!reasoning.isBlank()) {
                fullOutput.append(reasoning).append("\n\n");
            }

            List<AgentAction> actions = parser.parse(aiResponse);

            if (actions.isEmpty()) {
                stallCount++;
                if (stallCount >= 2) {
                    // Model keeps producing prose — give up and show what we have
                    break;
                }
                // Push the model back to doing actual work
                currentMessage = "You must use ACTION blocks to do the work. "
                        + "Do NOT write explanations. "
                        + "Use WRITE_FILE to create files, RUN_COMMAND to build. "
                        + "Original task: " + input;
                continue;
            }

            stallCount = 0;
            var result = executor.execute(actions);
            memory.add("EXECUTION: " + result.getOutput());
            fullOutput.append(result.getOutput()).append("\n");

            if (!needsNextIteration(actions, result.isFailed())) {
                break;
            }

            currentMessage = "Results:\n"
                    + result.getOutput()
                    + "\nContinue. Write the remaining files and layers. "
                    + "When ALL files exist, run the build with RUN_COMMAND.";
        }

        return fullOutput.toString().trim();
    }

    /**
     * Stop only when a RUN_COMMAND succeeded — meaning all code is written and verified.
     * Keep going for: reads (need to act on them), writes (more layers likely needed), failures.
     */
    private boolean needsNextIteration(List<AgentAction> actions, boolean failed) {
        if (failed) return true;

        boolean ranCommand = actions.stream().anyMatch(a -> a.type() == ActionType.RUN_COMMAND);
        if (ranCommand) return false;

        return true; // still writing files — keep going
    }

    /**
     * Strips markdown formatting from AI reasoning text so users see clean output.
     * Caps at 300 chars because anything longer is an essay, not a note.
     */
    private String cleanReasoning(String aiResponse) {
        return Arrays.stream(aiResponse.split("(?=ACTION:)"))
                .filter(part -> !part.trim().startsWith("ACTION:"))
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .map(this::stripMarkdown)
                .filter(s -> !s.isBlank())
                .collect(Collectors.joining("\n\n"));
    }

    private String stripMarkdown(String text) {
        String s = text
                // Remove headers: ### Heading
                .replaceAll("(?m)^#{1,6}\\s+.*$", "")
                // Remove fenced code blocks and their content
                .replaceAll("(?s)```[a-zA-Z]*\\n.*?```", "")
                // Bold/italic → plain
                .replaceAll("\\*{1,3}([^*\n]+)\\*{1,3}", "$1")
                // Inline code → plain
                .replaceAll("`([^`\n]+)`", "$1")
                // Collapse blank lines
                .replaceAll("\n{3,}", "\n\n")
                .trim();

        // If after stripping the text is still a long essay, truncate it
        return s.length() > 300 ? s.substring(0, 300).stripTrailing() + "…" : s;
    }
}
