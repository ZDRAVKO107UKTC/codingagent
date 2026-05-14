package com.example.codingagent.controller;

import com.example.codingagent.memory.MemoryStore;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/memory")
public class MemoryController {

    private final MemoryStore memory;

    public MemoryController(MemoryStore memory) {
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
