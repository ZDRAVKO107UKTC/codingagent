package com.example.codingagent.memory;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class ConversationMemory {

    private final List<String> history = new ArrayList<>();

    public void add(String message) {

        history.add(message);

        if (history.size() > 30) {
            history.remove(0);
        }
    }

    public String getContext() {

        return String.join("\n", history);
    }

    public void clear() {
        history.clear();
    }
}