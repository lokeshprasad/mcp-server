# Spring AI MCP Server

This project implements a Spring Boot-based MCP host and a standalone MCP client.

## Features

- `db_operation` tool for MongoDB and MySQL queries
- `send_email` tool for SMTP email delivery
- Host runs as a Spring Boot application with standard input/output MCP transport
- Client launches the host process and calls MCP tools via stdin/stdout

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
