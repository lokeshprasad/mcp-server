# Spring AI MCP Server

This project implements a Spring Boot-based MCP host and a standalone MCP client.

## Features

- `db_operation` tool for MongoDB and MySQL queries
- `send_email` tool for SMTP email delivery
- Host runs as a Spring Boot application with standard input/output MCP transport
- Client launches the host process and calls MCP tools via stdin/stdout

## How MCP information flows

1. The client app (`ToolClientApp`) launches the host process (`ToolHostApplication`) using `StdioClientTransport`.
2. The host starts an MCP server with `McpServer.sync(new StdioServerTransport())` and registers tool metadata.
3. The client calls `initialize()` then `listTools()` to discover the tools exposed by the host.
4. When the client calls `callTool(...)`, the request is sent over stdin/stdout to the host.
5. The host routes the request to the registered tool handler, which executes service logic and returns an `McpSchema.CallToolResult`.
6. The response is sent back to the client, completing the tool call round trip.

## Running

1. Build the project:
   ```bash
   mvn clean package
   ```

2. Start the host manually:
   ```bash
   mvn spring-boot:run -Dspring-boot.run.main-class=com.example.mcp.ToolHostApplication
   ```

3. Run the client demo:
   ```bash
   mvn exec:java -Dexec.mainClass=com.example.mcp.ToolClientApp
   ```

## Configuration

Set database and mail settings in `src/main/resources/application.properties`.

- `spring.data.mongodb.uri`
- `spring.datasource.url`
- `spring.datasource.username`
- `spring.datasource.password`
- `spring.mail.host`
- `spring.mail.port`
- `spring.mail.username`
- `spring.mail.password`
