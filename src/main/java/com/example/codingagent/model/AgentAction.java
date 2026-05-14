package com.example.codingagent.model;

import lombok.Data;

@Data
public class AgentAction {
    private String type;
    private String path;
    private String content;
    private String command;
}