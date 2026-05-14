package com.example.codingagent.dto;

import java.util.List;

public record AgentResponse(
        String reply,
        List<String> memory,
        String workspace,
        String model
) {
}
