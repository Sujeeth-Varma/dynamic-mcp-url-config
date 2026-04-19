package in.sujeeth.mcpserver.model;

import io.modelcontextprotocol.spec.McpSchema;

public record ToolDefinition(
                String name,
                String description,
                String method,
                String url,
                McpSchema.JsonSchema inputSchema) {
}
