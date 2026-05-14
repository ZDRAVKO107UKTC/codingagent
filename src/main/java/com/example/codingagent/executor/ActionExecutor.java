package com.example.codingagent.executor;

import com.example.codingagent.model.AgentAction;
import com.example.codingagent.model.ExecutionResult;

import java.util.List;

public interface ActionExecutor {
    ExecutionResult execute(List<AgentAction> actions);
}
