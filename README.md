# Coding Agent

A self-contained AI coding assistant built with **Spring Boot 3.5**, **Spring AI 1.0**, and a local **Ollama** model. The agent reads a user prompt, generates structured file and shell actions, executes them inside a sandboxed workspace directory, and streams results back to a built-in web UI — all on a single port, no external services required.

---

## Features

- **File tools** — read, write, append, copy, move, delete files and directories, search by text
- **Shell tool** — run arbitrary shell commands inside the workspace (60-second timeout)
- **Workflow engine** — break large goals into steps via a planner, execute them one at a time or all at once, with automatic error-fixing retries
- **Conversation memory** — the last 30 messages are fed back into every prompt so the model has context
- **Workspace management** — switch the active workspace at runtime via the UI or API
- **Static web UI** — ships inside the JAR on the same port, no separate frontend build needed

---

## Tech Stack

| Layer | Technology |
|---|---|
| Runtime | Java 21 |
| Framework | Spring Boot 3.5 |
| AI integration | Spring AI 1.0 (Ollama) |
| LLM | `qwen2.5-coder:7b` (local, via Ollama) |
| Build | Maven |
| Utilities | Lombok |

---

## Prerequisites

1. **Java 21+**
2. **Maven** (or use the included `mvnw` wrapper)
3. **Ollama** running locally — [install guide](https://ollama.com)
4. The model pulled:
   ```bash
   ollama pull qwen2.5-coder:7b
   ```

---

## Getting Started

```bash
# Clone
git clone https://github.com/ZDRAVKO107UKTC/codingagent.git
cd codingagent

# Build and run
./mvnw spring-boot:run
# Windows
mvnw.cmd spring-boot:run
```

Open **http://localhost:8080** in your browser.

The workspace defaults to `./workspace` (created automatically on first run). Change it in the sidebar or via `POST /api/workspace`.

---

## Configuration

`src/main/resources/application.yml`:

```yaml
spring:
  ai:
    ollama:
      base-url: http://localhost:11434
      chat:
        model: qwen2.5-coder:7b

agent:
  workspace: ./workspace
```

| Property | Description |
|---|---|
| `spring.ai.ollama.base-url` | Ollama server URL |
| `spring.ai.ollama.chat.model` | Model used for all AI calls |
| `agent.workspace` | Default sandbox directory for all file and shell operations |

---

## REST API

### Agent

| Method | Path | Description |
|---|---|---|
| `POST` | `/api/agent` | Run a prompt and get executed action results |
| `GET` | `/api/agent/health` | Status, workspace path, model name, memory count |

**Request** (`POST /api/agent`):
```json
{ "prompt": "Create a Hello World Java class in projects/demo" }
```

**Response**:
```json
{
  "reply": "=== WRITE_FILE ===\nWritten: projects/demo/HelloWorld.java\n\n",
  "memory": ["USER: ...", "AI: ...", "EXECUTION: ..."],
  "workspace": "/absolute/path/to/workspace",
  "model": "qwen2.5-coder:7b"
}
```

### Memory

| Method | Path | Description |
|---|---|---|
| `GET` | `/api/memory` | Retrieve current conversation history |
| `DELETE` | `/api/memory` | Clear all memory entries |

### Workspace

| Method | Path | Description |
|---|---|---|
| `GET` | `/api/workspace` | Current workspace path and existence check |
| `POST` | `/api/workspace` | Change the active workspace at runtime |

**Request** (`POST /api/workspace`):
```json
{ "path": "/absolute/path/to/project" }
```

### Workflows

| Method | Path | Description |
|---|---|---|
| `GET` | `/api/workflows/status` | Active workflow goal and step checklist |
| `POST` | `/api/workflows/start` | Create a multi-step plan for a goal |
| `POST` | `/api/workflows/next` | Execute the next pending step |
| `POST` | `/api/workflows/run` | Execute all remaining steps automatically |

**Request** (`POST /api/workflows/start`):
```json
{ "prompt": "Build a REST API with Spring Boot" }
```

---

## Project Structure

```
src/main/java/com/example/codingagent/
├── CodingagentApplication.java
│
├── context/
│   ├── ContextProvider.java         ← interface: project structure + workspace info
│   ├── ProjectContextService.java   ← impl: walks workspace directory
│   └── WorkspaceService.java        ← manages the active workspace path (thread-safe)
│
├── controller/
│   ├── AgentController.java
│   ├── GlobalExceptionHandler.java  ← @RestControllerAdvice for all controllers
│   ├── HomeController.java
│   ├── MemoryController.java
│   ├── WorkflowController.java
│   └── WorkspaceController.java
│
├── dto/
│   ├── AgentHealthResponse.java
│   ├── AgentRequest.java
│   └── AgentResponse.java
│
├── executor/
│   ├── ActionExecutor.java    ← interface: execute a list of actions
│   └── AgentExecutor.java     ← impl: dispatches each action to ToolRegistry
│
├── memory/
│   ├── MemoryStore.java         ← interface: conversation history
│   └── ConversationMemory.java  ← impl: synchronized ring buffer, last 30 entries
│
├── model/
│   ├── ActionType.java     ← enum of all supported action types
│   ├── AgentAction.java    ← immutable record with static Builder
│   └── ExecutionResult.java
│
├── parser/
│   ├── ActionParser.java   ← interface: parse LLM text into AgentActions
│   └── CommandParser.java  ← impl: splits on ACTION: blocks, extracts fields
│
├── planner/
│   ├── Planner.java        ← interface: create a WorkflowState from a goal
│   └── PlannerService.java ← impl: asks LLM for STEP:/DESCRIPTION: blocks
│
├── prompt/
│   └── SystemPrompts.java  ← single source of truth for all LLM system prompts
│
├── service/
│   ├── Agent.java          ← interface: run a single prompt end-to-end
│   └── AgentService.java   ← impl: prompt → parse → execute → memory
│
├── tools/
│   ├── AgentTool.java           ← interface: supportedTypes() + execute()
│   ├── DefaultToolRegistry.java ← EnumMap-backed O(1) type-to-tool lookup
│   ├── FileTool.java            ← handles all file operations
│   ├── ShellTool.java           ← handles RUN_COMMAND
│   └── ToolRegistry.java        ← interface: find a tool by ActionType
│
└── workflow/
    ├── WorkflowMemory.java   ← holds the active WorkflowState
    ├── WorkflowService.java  ← multi-step orchestration with auto-fix on failure
    ├── WorkflowState.java    ← goal + ordered steps + current index
    └── WorkflowStep.java     ← step number, description, completed flag
```

---

## How the Agent Works

```
User prompt
     │
     ▼
AgentService.run()
     │  builds system prompt (project structure + conversation memory)
     │  calls Ollama via ChatClient
     ▼
LLM response  (raw ACTION blocks)
     │
     ▼
CommandParser.parse()
     │  splits on ACTION:, maps each block to an AgentAction record
     ▼
List<AgentAction>
     │
     ▼
AgentExecutor.execute()
     │  for each action → ToolRegistry.findTool(type) → tool.execute(action)
     ▼
ExecutionResult
     │  stored in ConversationMemory
     └─ returned to the caller / frontend
```

### Action block format

The LLM is instructed to respond exclusively in this format:

```
ACTION:
TYPE:WRITE_FILE
PATH:projects/demo/Main.java
CONTENT:
public class Main { ... }

ACTION:
TYPE:RUN_COMMAND
COMMAND:mvn compile
```

Supported types: `WRITE_FILE` `APPEND_FILE` `READ_FILE` `LIST_FILES` `CREATE_FOLDER` `DELETE_FILE` `DELETE_FOLDER` `MOVE_FILE` `COPY_FILE` `SEARCH_FILES` `RUN_COMMAND`

### Workflow mode

`WorkflowService` adds a planning layer on top of the single-prompt agent:

1. **Start** — `PlannerService` prompts the LLM for a numbered step list and stores it in `WorkflowMemory`
2. **Execute next** — takes the current step, generates actions, executes them; if any action fails, a second LLM call attempts an automatic fix before moving on
3. **Run all** — loops `executeNextStep()` until all steps are completed

---

## Adding a New Action Type

1. Add the constant to `ActionType`:
   ```java
   RENAME_FILE
   ```

2. Add a case to `CommandParser.parseBlock()`:
   ```java
   case RENAME_FILE -> AgentAction.builder(type)
       .source(extract(block, "SOURCE:", "DEST:"))
       .destination(extractToEnd(block, "DEST:"))
       .build();
   ```

3. Add a case to `FileTool.execute()` (or create a new `AgentTool` implementation):
   ```java
   case RENAME_FILE -> renameFile(action.source(), action.destination());
   ```

4. Document the new action in `SystemPrompts.ACTION_REFERENCE`.

No other files need to change — `DefaultToolRegistry` discovers tools automatically via Spring's `List<AgentTool>` injection and `AgentExecutor` stays untouched.

---

## License

MIT
