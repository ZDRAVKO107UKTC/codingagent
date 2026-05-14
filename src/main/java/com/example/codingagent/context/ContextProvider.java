package com.example.codingagent.context;

public interface ContextProvider {
    String getProjectStructure();
    String getWorkspacePath();
    boolean workspaceExists();
}
