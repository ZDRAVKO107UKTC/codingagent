package com.example.codingagent.tools;

import com.example.codingagent.model.ActionType;

import java.util.Optional;

public interface ToolRegistry {
    Optional<AgentTool> findTool(ActionType type);
}
