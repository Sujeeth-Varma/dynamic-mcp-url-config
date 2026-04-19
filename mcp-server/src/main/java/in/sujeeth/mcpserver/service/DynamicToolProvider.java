package in.sujeeth.mcpserver.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import in.sujeeth.mcpserver.model.ToolDefinition;
import io.modelcontextprotocol.spec.McpSchema;

@Service
public class DynamicToolProvider {

    private static final Logger logger = LoggerFactory.getLogger(DynamicToolProvider.class);

    private final RestToolAdapter restToolAdapter;
    private final Map<String, ToolDefinition> toolsByName;

    public DynamicToolProvider(ToolDefinitionAssembler assembler, RestToolAdapter restToolAdapter) {
        this.restToolAdapter = restToolAdapter;
        this.toolsByName = assembler.assemble().stream()
                .collect(Collectors.toMap(
                        ToolDefinition::name,
                        Function.identity(),
                        (left, right) -> right,
                        java.util.LinkedHashMap::new));

        logger.info("Registered {} dynamic MCP tools: {}", toolsByName.size(), toolsByName.keySet());
    }

    public List<McpSchema.Tool> getTools() {
        return toolsByName.values().stream()
                .map(definition -> new McpSchema.Tool.Builder()
                        .name(definition.name())
                        .description(definition.description())
                        .inputSchema(definition.inputSchema())
                        .build())
                .toList();
    }

    public Object executeTool(String toolName, Map<String, Object> arguments) {
        ToolDefinition tool = toolsByName.get(toolName);
        if (tool == null) {
            throw new IllegalArgumentException("Unknown tool: " + toolName);
        }

        String result = restToolAdapter.execute(tool.method(), tool.url(), arguments == null ? Map.of() : arguments);

        Map<String, Object> response = new HashMap<>();
        response.put("content", List.of(Map.of(
                "type", "text",
                "text", result)));
        return response;
    }
}
