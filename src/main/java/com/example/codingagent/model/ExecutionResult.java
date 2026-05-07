package com.example.codingagent.model;

public class ExecutionResult {

    private String output;
    private boolean failed;

    public ExecutionResult(String output, boolean failed) {
        this.output = output;
        this.failed = failed;
    }

    public String getOutput() {
        return output;
    }

    public boolean isFailed() {
        return failed;
    }
}