package com.example.codingagent.dto;

public record AgentHealthResponse(
        String status,
        String workspace,
        boolean workspaceReady,
        int memoryEntries,
        String model
) {
}
