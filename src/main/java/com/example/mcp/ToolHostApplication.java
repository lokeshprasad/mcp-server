package com.example.mcp;

import io.modelcontextprotocol.server.McpServer;
import io.modelcontextprotocol.server.McpSyncServer;
import io.modelcontextprotocol.server.transport.StdioServerTransport;
import io.modelcontextprotocol.spec.McpSchema;
import io.modelcontextprotocol.spec.McpSchema.TextContent;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.function.Function;

@SpringBootApplication
public class ToolHostApplication {

    public static void main(String[] args) throws Exception {
        ConfigurableApplicationContext context = new SpringApplicationBuilder(ToolHostApplication.class)
                .web(WebApplicationType.NONE)
                .run(args);

        DbToolService dbToolService = context.getBean(DbToolService.class);
        EmailToolService emailToolService = context.getBean(EmailToolService.class);

        String genericObjectSchema = "{\"type\":\"object\",\"additionalProperties\":true}";

        McpSyncServer server = McpServer.sync(new StdioServerTransport())
                .serverInfo("spring-ai-mcp-host", "1.0.0")
                .tool(new McpSchema.Tool("db_operation", "Execute a MongoDB or MySQL operation", genericObjectSchema), arguments -> handleDbOperation(dbToolService, arguments))
                .tool(new McpSchema.Tool("send_email", "Send an email via SMTP", genericObjectSchema), arguments -> handleSendEmail(emailToolService, arguments))
                .build();

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            server.closeGracefully();
            context.close();
        }));

        System.out.println("MCP host ready. Waiting for client requests...");
        new CountDownLatch(1).await();
    }

    private static McpSchema.CallToolResult handleDbOperation(DbToolService dbToolService, Map<String, Object> arguments) {
        try {
            Object payload = dbToolService.execute(arguments);
            return new McpSchema.CallToolResult(List.of(new TextContent(serializePayload(payload))), false);
        }
        catch (Exception ex) {
            return new McpSchema.CallToolResult(List.of(new TextContent("DB operation failed: " + ex.getMessage())), true);
        }
    }

    private static McpSchema.CallToolResult handleSendEmail(EmailToolService emailToolService, Map<String, Object> arguments) {
        try {
            String status = emailToolService.sendEmail(arguments);
            return new McpSchema.CallToolResult(List.of(new TextContent(status)), false);
        }
        catch (Exception ex) {
            return new McpSchema.CallToolResult(List.of(new TextContent("Email send failed: " + ex.getMessage())), true);
        }
    }

    private static String serializePayload(Object payload) {
        if (payload == null) {
            return "null";
        }
        if (payload instanceof String s) {
            return s;
        }
        try {
            return new com.fasterxml.jackson.databind.ObjectMapper()
                    .writerWithDefaultPrettyPrinter()
                    .writeValueAsString(payload);
        }
        catch (Exception ex) {
            return payload.toString();
        }
    }
}
