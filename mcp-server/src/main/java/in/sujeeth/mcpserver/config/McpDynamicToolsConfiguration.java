package in.sujeeth.mcpserver.config;

import java.util.List;
import java.util.Map;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.ParameterizedTypeReference;

import com.fasterxml.jackson.databind.ObjectMapper;

import in.sujeeth.mcpserver.service.DynamicToolProvider;
import io.modelcontextprotocol.spec.McpSchema;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.function.FunctionToolCallback;

@Configuration
public class McpDynamicToolsConfiguration {

    @Bean
    public List<ToolCallback> dynamicTools(DynamicToolProvider dynamicToolProvider) {
        List<McpSchema.Tool> tools = dynamicToolProvider.getTools();
        ObjectMapper objectMapper = new ObjectMapper();
        return tools.stream()
                .map(tool -> {
                    String schemaJson;
                    try {
                        schemaJson = objectMapper.writeValueAsString(tool.inputSchema());
                    } catch (Exception exception) {
                        throw new IllegalStateException(
                                "Failed to serialize tool input schema for tool: " + tool.name(),
                                exception);
                    }

                    return FunctionToolCallback.<Map<String, Object>, Object>builder(
                            tool.name(),
                            (args, ctx) -> dynamicToolProvider.executeTool(tool.name(), args))
                            .description(tool.description())
                            .inputSchema(schemaJson)
                            .inputType(new ParameterizedTypeReference<Map<String, Object>>() {
                            })
                            .build();
                })
                .map(callback -> (ToolCallback) callback)
                .toList();
    }
}
