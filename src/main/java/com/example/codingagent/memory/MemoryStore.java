package com.example.codingagent.memory;

import java.util.List;

public interface MemoryStore {
    void add(String message);
    String getContext();
    List<String> getHistory();
    int size();
    void clear();
}
