package com.example.codingagent.tools;

import com.example.codingagent.model.ActionType;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
public class DefaultToolRegistry implements ToolRegistry {

    private final Map<ActionType, AgentTool> registry;

    public DefaultToolRegistry(List<AgentTool> tools) {
        this.registry = new EnumMap<>(ActionType.class);
        tools.forEach(tool ->
                tool.supportedTypes().forEach(type -> registry.put(type, tool))
        );
    }

    @Override
    public Optional<AgentTool> findTool(ActionType type) {
        return Optional.ofNullable(registry.get(type));
    }
}
