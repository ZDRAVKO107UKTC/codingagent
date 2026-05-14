package com.example.codingagent.model;

public record AgentAction(
        ActionType type,
        String path,
        String content,
        String command,
        String source,
        String destination,
        String query
) {
    public static Builder builder(ActionType type) {
        return new Builder(type);
    }

    public static final class Builder {
        private final ActionType type;
        private String path, content, command, source, destination, query;

        private Builder(ActionType type) {
            this.type = type;
        }

        public Builder path(String p)        { this.path = p;        return this; }
        public Builder content(String c)     { this.content = c;     return this; }
        public Builder command(String c)     { this.command = c;     return this; }
        public Builder source(String s)      { this.source = s;      return this; }
        public Builder destination(String d) { this.destination = d; return this; }
        public Builder query(String q)       { this.query = q;       return this; }

        public AgentAction build() {
            return new AgentAction(type, path, content, command, source, destination, query);
        }
    }
}
