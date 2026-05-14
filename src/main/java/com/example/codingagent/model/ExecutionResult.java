package com.example.codingagent.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ExecutionResult {
    private final String output;
    private final boolean failed;
}