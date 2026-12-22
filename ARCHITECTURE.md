# AI Employee Assistant Architecture

## 1. Purpose

The AI Employee Assistant understands natural-language employee requests and invokes Java methods through LangChain4j tool calling. It can retrieve employee information, search the employee directory, add employees, and update employee email addresses.

## 2. High-Level Architecture

```mermaid
sequenceDiagram
    participant U as User
    participant C as Console Application
    participant AS as LangChain4j AI Service
    participant M as Ollama Chat Model
    participant T as EmployeeTools
    participant D as In-Memory Employee Directory

    U->>C: Natural-language request
    C->>AS: employeeAssistant.chat(request)
    AS->>M: Request + tool specifications
    alt Tool required
        M-->>AS: Tool execution request
        AS->>T: Invoke annotated Java method
        T->>D: Read or update employee data
        D-->>T: Employee data / operation result
        T-->>AS: Tool result
        AS->>M: Tool result for final response
        M-->>AS: Natural-language answer
    else Tool not required
        M-->>AS: Direct answer
    end
    AS-->>C: Assistant response
    C-->>U: Display answer
```

## 3. Main Components

| Component | Responsibility |
|---|---|
| `EmployeeAssistantApplication` | Entry point, console loop, and AI service construction |
| `EmployeeAssistant` interface | AI Service contract used by the application |
| `@SystemMessage` | Instructs the assistant to use tools and avoid inventing employee data |
| `OllamaChatModel` | Sends requests and tool specifications to the selected LLM |
| `EmployeeTools` | Java class containing callable employee operations |
| `@Tool` | Exposes a Java method as an LLM-callable tool |
| `@P` | Describes tool parameters for the LLM |
| `Employee` record | Employee data model |
| `LinkedHashMap<Integer, Employee>` | In-memory employee directory |

## 4. Tool Calling Flow

1. The application creates an AI Service proxy for `EmployeeAssistant`.
2. LangChain4j inspects `EmployeeTools` and converts annotated methods into tool specifications.
3. The user enters a natural-language request.
4. The AI Service sends the request and available tool descriptions to the chat model.
5. The model decides whether it needs a tool.
6. If required, the model returns a structured tool execution request.
7. LangChain4j invokes the matching Java method with parsed arguments.
8. The tool result is returned to the model.
9. The model produces a natural-language final answer.
10. The answer is displayed to the user.

## 5. Available Tools

| Tool method | Operation |
|---|---|
| `getEmployeeById` | Retrieve complete information for one employee by numeric ID |
| `searchEmployees` | Search employee name, role, department, skill keyword, or email |
| `listEmployees` | Return all employee records |
| `updateEmployeeEmail` | Validate and update an employee email address |
| `addEmployee` | Validate and add a new employee record |

## 6. Architectural Layers

```text
+---------------------------------------------------+
| Presentation Layer                                |
| Console input and output                          |
+-----------------------+---------------------------+
                        |
+---------------------------------------------------+
| AI Service Layer                                  |
| EmployeeAssistant proxy and system instructions   |
+-----------------------+---------------------------+
                        |
+---------------------------------------------------+
| Orchestration Layer                               |
| LangChain4j tool invocation and result handling   |
+-----------------------+---------------------------+
                        |
+---------------------------------------------------+
| Model Layer                                       |
| OllamaChatModel and tool-capable local LLM        |
+-----------------------+---------------------------+
                        |
+---------------------------------------------------+
| Business Operation Layer                          |
| EmployeeTools methods                             |
+-----------------------+---------------------------+
                        |
+---------------------------------------------------+
| Data Layer                                        |
| In-memory employee directory                      |
+---------------------------------------------------+
```

## 7. State Management

Employee data is stored in a process-local `LinkedHashMap`. Updates and additions remain visible only while the application is running. Data resets when the application restarts.

This design keeps the project focused on AI Services and tool calling. A production implementation should replace the map with a transactional database or HR system client.

## 8. Configuration

| Environment variable | Default | Purpose |
|---|---|---|
| `OLLAMA_BASE_URL` | `http://localhost:11434` | Ollama server address |
| `OLLAMA_CHAT_MODEL` | `llama3.2` | Ollama chat model name |

The selected model must support tool calling. Tool selection quality depends on model capability and prompt clarity.

## 9. Design Decisions

- **High-level AI Services API:** Reduces boilerplate for tool specification, invocation, and response generation.
- **Typed Java tools:** Tool parameters and return values are implemented as normal Java methods.
- **Clear tool descriptions:** Improve the model's ability to choose the correct operation.
- **Validation inside tools:** Business validation remains in Java rather than trusting model-generated arguments blindly.
- **In-memory storage:** Keeps the demonstration simple and self-contained.

## 10. Error Handling

Application-level errors are caught and displayed with guidance about tool-capable models. Tool methods return explicit error messages for unknown employee IDs and invalid email addresses. These messages are sent back to the model so it can explain the failure naturally.

## 11. Security and Safety Considerations

- Tool methods should validate all model-generated input.
- Write operations should use stricter validation and authorization in production.
- Sensitive employee data should not be sent to external model providers without approval.
- Persistent implementations need audit logging and access control.
- Human approval is recommended before destructive or high-impact operations.

## 12. Extension Points

Possible future enhancements include:

- Database-backed employee repository
- Additional tools for leave balance, payroll, and organization hierarchy
- Role-based authorization before sensitive operations
- Tool approval workflows for write operations
- Conversation memory for multi-turn employee tasks
- Integration with real HR APIs
- Structured output and audit events for every tool invocation
