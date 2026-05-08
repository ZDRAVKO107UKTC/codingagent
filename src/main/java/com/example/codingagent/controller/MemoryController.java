package com.example.codingagent.controller;

import com.example.codingagent.memory.ConversationMemory;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/memory")
public class MemoryController {

    private final ConversationMemory memory;

    public MemoryController(
            ConversationMemory memory
    ) {

        this.memory = memory;
    }

    @GetMapping
    public List<String> getMemory() {
        String context = memory.getContext();
        if (context == null || context.trim().isEmpty()) {
            return List.of();
        }
        // Split the context into lines for better display
        return Arrays.asList(context.split("\n"));
    }

    @DeleteMapping
    public String clearMemory() {

        memory.clear();

        return "Memory cleared";
    }
}