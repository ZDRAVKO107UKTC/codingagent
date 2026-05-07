package com.example.codingagent.parser;

import com.example.codingagent.model.AgentAction;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class CommandParser {

    public List<AgentAction> parseMany(String response) {

        List<AgentAction> actions = new ArrayList<>();

        String[] blocks = response.split("(?=ACTION:)");

        for (String block : blocks) {

            block = block.trim();

            if (block.isBlank()) {
                continue;
            }

            AgentAction action = new AgentAction();

            if (block.contains("TYPE:WRITE_FILE")) {

                action.setType("WRITE_FILE");

                action.setPath(
                        extract(block, "PATH:", "CONTENT:")
                );

                action.setContent(
                        extractToEnd(block, "CONTENT:")
                );

                actions.add(action);
            }

            else if (block.contains("TYPE:READ_FILE")) {

                action.setType("READ_FILE");

                action.setPath(
                        extractToEnd(block, "PATH:")
                );

                actions.add(action);
            }

            else if (block.contains("TYPE:LIST_FILES")) {

                action.setType("LIST_FILES");

                action.setPath(
                        extractToEnd(block, "PATH:")
                );

                actions.add(action);
            }

            else if (block.contains("TYPE:CREATE_FOLDER")) {

                action.setType("CREATE_FOLDER");

                action.setPath(
                        extractToEnd(block, "PATH:")
                );

                actions.add(action);
            }

            else if (block.contains("TYPE:DELETE_FILE")) {

                action.setType("DELETE_FILE");

                action.setPath(
                        extractToEnd(block, "PATH:")
                );

                actions.add(action);
            }

            else if (block.contains("TYPE:RUN_COMMAND")) {

                action.setType("RUN_COMMAND");

                action.setCommand(
                        extractToEnd(block, "COMMAND:")
                );

                actions.add(action);
            }
        }

        return actions;
    }

    private String extract(
            String text,
            String start,
            String end
    ) {

        int startIndex = text.indexOf(start);

        int endIndex = text.indexOf(end);

        if (startIndex == -1 || endIndex == -1) {
            return "";
        }

        return text.substring(
                startIndex + start.length(),
                endIndex
        ).trim();
    }

    private String extractToEnd(
            String text,
            String start
    ) {

        int startIndex = text.indexOf(start);

        if (startIndex == -1) {
            return "";
        }

        return text.substring(
                startIndex + start.length()
        ).trim();
    }
}