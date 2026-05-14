package com.example.codingagent.service;

import com.example.codingagent.context.ProjectContextService;
import com.example.codingagent.executor.AgentExecutor;
import com.example.codingagent.memory.ConversationMemory;
import com.example.codingagent.model.AgentAction;
import com.example.codingagent.parser.CommandParser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class AgentService {

    private final ChatClient chatClient;

    private final CommandParser parser;

    private final AgentExecutor executor;

    private final ConversationMemory memory;

    private final ProjectContextService projectContext;

    public AgentService(
            ChatClient.Builder builder,
            CommandParser parser,
            AgentExecutor executor,
            ConversationMemory memory,
            ProjectContextService projectContext
    ) {

        this.chatClient = builder.build();

        this.parser = parser;

        this.executor = executor;

        this.memory = memory;

        this.projectContext = projectContext;
    }

    public String run(String prompt) {

        String structure =
                projectContext.getProjectStructure();

        String previous =
                memory.getContext();

        String aiResponse = chatClient.prompt()

                .system("""
                You are an autonomous coding agent.
                
                You have memory of previous actions.
                
                Current project structure:
                %s
                
                Previous conversation:
                %s
                
                You can:
                
                - create files
                - read files
                - list files
                - create folders
                - delete files
                - run commands
                
                Respond ONLY using:
                
                ACTION:
                TYPE:WRITE_FILE
                PATH:projects/demo/Main.java
                CONTENT:
                code
                
                ACTION:
                TYPE:READ_FILE
                PATH:projects/demo/Main.java
                
                ACTION:
                TYPE:LIST_FILES
                PATH:projects/demo
                
                ACTION:
                TYPE:CREATE_FOLDER
                PATH:projects/demo
                
                ACTION:
                TYPE:DELETE_FILE
                PATH:projects/demo/Test.java
                
                ACTION:
                TYPE:RUN_COMMAND
                COMMAND:mvn clean install
                
                Rules:
                - No markdown
                - No explanations
                - Relative paths only
                - Use projects/
""".formatted(structure, previous))

                .user(prompt)

                .call()

                .content();

        memory.add("USER: " + prompt);

        memory.add("AI: " + aiResponse);

        log.info("AI response: {}", aiResponse);

        List<AgentAction> actions =
                parser.parseMany(aiResponse);

        if (actions.isEmpty()) {

            return "No valid actions.\n\nAI RESPONSE:\n"
                    + aiResponse;
        }

        var executionResult = executor.executeMany(actions);

        memory.add("EXECUTION: " + executionResult.getOutput());

        return executionResult.getOutput();
    }
}