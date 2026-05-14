package com.example.codingagent.parser;

import com.example.codingagent.model.ActionType;
import com.example.codingagent.model.AgentAction;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
public class CommandParser implements ActionParser {

    @Override
    public List<AgentAction> parse(String response) {
        List<AgentAction> actions = new ArrayList<>();

        for (String block : response.split("(?=ACTION:)")) {
            block = block.trim();
            if (block.isBlank()) continue;
            parseBlock(block).ifPresent(actions::add);
        }

        return actions;
    }

    private Optional<AgentAction> parseBlock(String block) {
        Optional<ActionType> typeOpt = extractType(block);
        if (typeOpt.isEmpty()) return Optional.empty();

        ActionType type = typeOpt.get();

        AgentAction action = switch (type) {
            case WRITE_FILE, APPEND_FILE -> AgentAction.builder(type)
                    .path(extract(block, "PATH:", "CONTENT:"))
                    .content(stripCodeFences(extractToEnd(block, "CONTENT:")))
                    .build();
            case READ_FILE, LIST_FILES, CREATE_FOLDER, DELETE_FILE, DELETE_FOLDER -> AgentAction.builder(type)
                    .path(extractToEnd(block, "PATH:"))
                    .build();
            case MOVE_FILE, COPY_FILE -> AgentAction.builder(type)
                    .source(extract(block, "SOURCE:", "DEST:"))
                    .destination(extractToEnd(block, "DEST:"))
                    .build();
            case SEARCH_FILES -> AgentAction.builder(type)
                    .path(extract(block, "PATH:", "QUERY:"))
                    .query(extractToEnd(block, "QUERY:"))
                    .build();
            case RUN_COMMAND -> AgentAction.builder(type)
                    .command(extractToEnd(block, "COMMAND:"))
                    .build();
        };

        return Optional.of(action);
    }

    private Optional<ActionType> extractType(String block) {
        for (ActionType type : ActionType.values()) {
            if (block.contains("TYPE:" + type.name())) {
                return Optional.of(type);
            }
        }
        return Optional.empty();
    }

    private String extract(String text, String start, String end) {
        int s = text.indexOf(start);
        int e = text.indexOf(end);
        if (s == -1 || e == -1 || e <= s) return "";
        return text.substring(s + start.length(), e).trim();
    }

    private String extractToEnd(String text, String start) {
        int s = text.indexOf(start);
        if (s == -1) return "";
        return text.substring(s + start.length()).trim();
    }

    /**
     * Removes markdown code fences (```language ... ```) that LLMs sometimes
     * add around code inside CONTENT blocks, which would corrupt the saved file.
     */
    private String stripCodeFences(String content) {
        // Remove opening fence: ```java, ```xml, ```, etc.
        String stripped = content.replaceAll("(?m)^```[a-zA-Z]*\\r?\\n?", "");
        // Remove closing fence
        stripped = stripped.replaceAll("(?m)^```\\s*$", "");
        return stripped.trim();
    }
}
