package com.example.codingagent.memory;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class ConversationMemory implements MemoryStore {

    private static final int MAX_ENTRIES = 30;

    private final List<String> history = new ArrayList<>();

    @Override
    public synchronized void add(String message) {
        history.add(message);
        if (history.size() > MAX_ENTRIES) {
            history.remove(0);
        }
    }

    @Override
    public synchronized String getContext() {
        return String.join("\n", history);
    }

    @Override
    public synchronized List<String> getHistory() {
        return List.copyOf(history);
    }

    @Override
    public synchronized int size() {
        return history.size();
    }

    @Override
    public synchronized void clear() {
        history.clear();
    }
}
