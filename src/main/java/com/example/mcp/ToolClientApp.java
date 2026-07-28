package com.example.mcp;

import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.client.transport.ServerParameters;
import io.modelcontextprotocol.client.transport.StdioClientTransport;
import io.modelcontextprotocol.spec.McpSchema;

import java.time.Duration;
import java.util.List;
import java.util.Map;

public class ToolClientApp {

    public static void main(String[] args) throws Exception {
        String javaExecutable = System.getProperty("java.home") + "/bin/java";
        String classpath = System.getProperty("java.class.path");

        ServerParameters serverParameters = ServerParameters.builder(javaExecutable)
                .args("-cp", classpath, "com.example.mcp.ToolHostApplication")
                .build();

        try (McpSyncClient client = McpClient.sync(new StdioClientTransport(serverParameters))
                .requestTimeout(Duration.ofSeconds(30))
                .clientInfo(new McpSchema.Implementation("spring-ai-mcp-client", "1.0.0"))
                .build()) {

            System.out.println("Initializing MCP client...");
            client.initialize();

            McpSchema.ListToolsResult toolList = client.listTools();
            System.out.println("Available tools:");
            toolList.tools().forEach(tool -> System.out.println(" - " + tool.name() + ": " + tool.description()));

            if (args.length == 0) {
                System.out.println("\nNo tool call provided. Example usage:");
                System.out.println("  java -cp <classpath> com.example.mcp.ToolClientApp mysql");
                System.out.println("  java -cp <classpath> com.example.mcp.ToolClientApp mongo");
                System.out.println("  java -cp <classpath> com.example.mcp.ToolClientApp email");
                return;
            }

            String command = args[0].toLowerCase();
            switch (command) {
                case "mysql" -> callDbOperation(client, "mysql", Map.of("dbType", "mysql", "query", "SELECT 1 AS value"));
                case "mongo" -> callDbOperation(client, "mongodb", Map.of("dbType", "mongodb", "collection", "test_collection", "filter", "{}"));
                case "email" -> callSendEmail(client, Map.of("to", "recipient@example.com", "subject", "Hello from MCP", "body", "This is a test email."));
                default -> System.out.println("Unknown command: " + command);
            }
        }
    }

    private static void callDbOperation(McpSyncClient client, String mode, Map<String, Object> arguments) {
        System.out.println("Calling db_operation (" + mode + ")...");
        McpSchema.CallToolResult result = client.callTool(new McpSchema.CallToolRequest("db_operation", arguments));
        printResult(result);
    }

    private static void callSendEmail(McpSyncClient client, Map<String, Object> arguments) {
        System.out.println("Calling send_email...");
        McpSchema.CallToolResult result = client.callTool(new McpSchema.CallToolRequest("send_email", arguments));
        printResult(result);
    }

    private static void printResult(McpSchema.CallToolResult result) {
        result.content().forEach(content -> System.out.println(content.toString()));
        if (Boolean.TRUE.equals(result.isError())) {
            System.err.println("Tool returned an error.");
        }
    }
}
