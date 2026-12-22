package com.example.employeeassistant;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.SystemMessage;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class EmployeeAssistantApplication {

    @SystemMessage("""
            You are an AI-powered employee assistant.
            Use the available employee tools whenever a request requires employee data or an employee operation.
            Do not invent employee details. If a tool reports that no employee exists, explain that clearly.
            Ask a brief clarification when a required value is missing.
            """)
    interface EmployeeAssistant {
        String chat(String request);
    }

    public static void main(String[] args) {
        ChatModel model = OllamaChatModel.builder()
                .baseUrl(setting("OLLAMA_BASE_URL", "http://localhost:11434"))
                .modelName(setting("OLLAMA_CHAT_MODEL", "llama3.2"))
                .temperature(0.1)
                .build();

        EmployeeAssistant assistant = AiServices.builder(EmployeeAssistant.class)
                .chatModel(model)
                .tools(new EmployeeTools())
                .build();

        System.out.println("AI Employee Assistant");
        System.out.println("Examples:");
        System.out.println("  Show me employee 101");
        System.out.println("  Find employees who work in engineering");
        System.out.println("  Update employee 101 email to aarav@example.org");
        System.out.println("  Add employee Maya Kapoor, QA Engineer in Engineering, email maya@example.com, 4 years experience");
        System.out.println("Type 'exit' or 'quit' to stop.");

        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                System.out.print("\nYou: ");
                if (!scanner.hasNextLine()) {
                    break;
                }

                String request = scanner.nextLine().trim();
                if (request.isEmpty()) {
                    continue;
                }
                if (request.equalsIgnoreCase("exit") || request.equalsIgnoreCase("quit")) {
                    System.out.println("Goodbye!");
                    break;
                }

                try {
                    System.out.println("Assistant: " + assistant.chat(request));
                } catch (RuntimeException e) {
                    System.err.println("Assistant request failed: " + e.getMessage());
                    System.err.println("Tool calling requires an Ollama model with tool support, such as llama3.2.");
                }
            }
        }
    }

    private static String setting(String environmentVariable, String defaultValue) {
        String value = System.getenv(environmentVariable);
        return value == null || value.isBlank() ? defaultValue : value;
    }

    private record Employee(int id, String name, String role, String department,
                            String email, int yearsExperience) {
        Employee withEmail(String newEmail) {
            return new Employee(id, name, role, department, newEmail, yearsExperience);
        }

        String display() {
            return "ID: " + id
                    + ", Name: " + name
                    + ", Role: " + role
                    + ", Department: " + department
                    + ", Email: " + email
                    + ", Experience: " + yearsExperience + " years";
        }
    }

    private static class EmployeeTools {
        private final AtomicInteger nextId = new AtomicInteger(109);
        private final Map<Integer, Employee> employees = new LinkedHashMap<>();

        EmployeeTools() {
            addSeedEmployee(101, "Aarav Sharma", "Senior Java Developer", "Engineering",
                    "aarav.sharma@example.com", 8);
            addSeedEmployee(102, "Priya Patel", "HR Business Partner", "Human Resources",
                    "priya.patel@example.com", 6);
            addSeedEmployee(103, "Rahul Verma", "Data Scientist", "Analytics",
                    "rahul.verma@example.com", 5);
            addSeedEmployee(104, "Sneha Iyer", "DevOps Engineer", "Engineering",
                    "sneha.iyer@example.com", 7);
            addSeedEmployee(105, "Vikram Singh", "Finance Manager", "Finance",
                    "vikram.singh@example.com", 10);
            addSeedEmployee(106, "Neha Kulkarni", "UI/UX Designer", "Product",
                    "neha.kulkarni@example.com", 4);
        }

        private void addSeedEmployee(int id, String name, String role, String department,
                                     String email, int yearsExperience) {
            employees.put(id, new Employee(id, name, role, department, email, yearsExperience));
        }

        @Tool("Returns complete information for one employee using the numeric employee ID")
        public String getEmployeeById(@P("numeric employee ID") int employeeId) {
            Employee employee = employees.get(employeeId);
            return employee == null
                    ? "No employee found with ID " + employeeId
                    : employee.display();
        }

        @Tool("Searches employees by name, role, department, skill keyword, or email text")
        public String searchEmployees(@P("text to search in employee names, roles, departments, and emails") String searchText) {
            String needle = searchText.toLowerCase();
            String matches = employees.values().stream()
                    .filter(employee -> employee.display().toLowerCase().contains(needle))
                    .sorted(Comparator.comparing(Employee::id))
                    .map(Employee::display)
                    .collect(Collectors.joining("\n"));
            return matches.isBlank()
                    ? "No employees matched '" + searchText + "'"
                    : matches;
        }

        @Tool("Lists all employees in the company directory")
        public String listEmployees() {
            return employees.values().stream()
                    .sorted(Comparator.comparing(Employee::id))
                    .map(Employee::display)
                    .collect(Collectors.joining("\n"));
        }

        @Tool("Updates the email address of an existing employee")
        public String updateEmployeeEmail(@P("numeric employee ID") int employeeId,
                                          @P("new email address") String newEmail) {
            Employee employee = employees.get(employeeId);
            if (employee == null) {
                return "No employee found with ID " + employeeId;
            }
            if (newEmail == null || !newEmail.contains("@")) {
                return "The email address is invalid";
            }
            employees.put(employeeId, employee.withEmail(newEmail));
            return "Updated employee email. " + employees.get(employeeId).display();
        }

        @Tool("Adds a new employee to the employee directory")
        public String addEmployee(@P("full employee name") String name,
                                  @P("job role") String role,
                                  @P("department") String department,
                                  @P("email address") String email,
                                  @P("years of experience") int yearsExperience) {
            if (email == null || !email.contains("@")) {
                return "The email address is invalid";
            }
            int id = nextId.getAndIncrement();
            Employee employee = new Employee(id, name, role, department, email, yearsExperience);
            employees.put(id, employee);
            return "Added employee. " + employee.display();
        }
    }
}
