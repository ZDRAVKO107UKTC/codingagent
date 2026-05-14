package com.example.codingagent.parser;

import com.example.codingagent.model.AgentAction;

import java.util.List;

public interface ActionParser {
    List<AgentAction> parse(String response);
}
