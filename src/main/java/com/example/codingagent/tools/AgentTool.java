package com.example.codingagent.tools;

import com.example.codingagent.model.ActionType;
import com.example.codingagent.model.AgentAction;

import java.util.Set;

public interface AgentTool {
    Set<ActionType> supportedTypes();
    String execute(AgentAction action);
}
