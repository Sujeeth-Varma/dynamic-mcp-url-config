# Dynamic MCP Server

A Spring AI MCP Server that dynamically registers tools from
inline `dynamic.tools.tools` entries in configuration.

The server uses **MCP Streamable HTTP** transport and exposes the MCP endpoint at `/mcp`.

## Features

- Dynamic tool registration at startup (no `@Tool` annotation per endpoint)
- Config-based tool definitions with URL placeholders (for example `{query}`)
- Generic outbound REST execution for configured/generated tools

## Demo Image
<img width="1907" height="970" alt="image" src="https://github.com/user-attachments/assets/4067fe14-be9a-4c6e-94c7-9fbbd4f49017" />


## Tech Stack

- Java 17
- Spring Boot 4
- Spring AI MCP Server (WebMVC / Streamable HTTP)

## Configuration

Main config file:

- [mcp-server/src/main/resources/application.yml](mcp-server/src/main/resources/application.yml)

Example:

```yaml
spring:
  ai:
    mcp:
      server:
        protocol: STREAMABLE
        streamable-http:
          mcp-endpoint: /mcp

dynamic:
  tools:
    - name: call_httpbin
      description: Echo request parameters using Httpbin
      method: GET
      url: https://httpbin.org/get?query={query}
```

Notes:

- Use `tools` for manual tool entries.
- Placeholders like `{query}` become required MCP tool inputs.

## Run

From [mcp-server](mcp-server):

```bash
./mvnw spring-boot:run
```

MCP endpoint:

- `http://localhost:8080/mcp`

## Build

```bash
./mvnw -DskipTests compile
```
