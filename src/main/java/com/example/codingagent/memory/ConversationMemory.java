package com.example.codingagent.memory;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class ConversationMemory {

    private final List<String> history = new ArrayList<>();

    public synchronized void add(String message) {
        history.add(message);
        if (history.size() > 30) {
            history.remove(0);
        }
    }

    public synchronized String getContext() {
        return String.join("\n", history);
    }

    public synchronized List<String> getHistory() {
        return List.copyOf(history);
    }

    public synchronized int size() {
        return history.size();
    }

    public synchronized void clear() {
        history.clear();
    }
}
