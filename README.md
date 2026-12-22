# AI-Powered Employee Assistant Using AI Services and Tools

A Java console application that uses LangChain4j AI Services and tool calling with an Ollama-hosted LLM. The assistant understands natural-language employee requests and invokes Java methods to retrieve or update employee information.

## Technologies

- Java 17+
- Maven
- LangChain4j 1.25.0 AI Services
- LangChain4j `@Tool` function calling
- Ollama

## Prerequisites

Install and start Ollama, then pull a tool-capable model:

```bash
ollama pull llama3.2
ollama serve
```

## Run

```bash
mvn compile exec:java
```

Try requests such as:

```text
Show me employee 101
Find employees who work in engineering
List all employees
Update employee 101 email to aarav@example.org
Add employee Maya Kapoor, QA Engineer in Engineering, email maya@example.com, 4 years experience
```

Type `exit` or `quit` to stop.

## Available tools

The LLM can invoke these Java methods automatically:

- `getEmployeeById` - retrieve one employee by numeric ID
- `searchEmployees` - search by name, role, department, skill keyword, or email
- `listEmployees` - list the complete employee directory
- `updateEmployeeEmail` - update an existing employee email address
- `addEmployee` - add a new employee record

Employee data is stored in memory and resets whenever the application restarts.

## Configuration

```bash
export OLLAMA_BASE_URL=http://localhost:11434
export OLLAMA_CHAT_MODEL=llama3.2
```

Tool calling quality depends on the selected Ollama model. If the model does not support tools or chooses not to call them, try another tool-capable model.
