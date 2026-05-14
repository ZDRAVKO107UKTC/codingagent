package com.example.codingagent.controller;

import com.example.codingagent.memory.ConversationMemory;
import org.springframework.web.bind.annotation.*;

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
        return memory.getHistory();
    }

    @DeleteMapping
    public String clearMemory() {

        memory.clear();

        return "Memory cleared";
    }
}