package in.sujeeth.mcpserver.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import in.sujeeth.mcpserver.config.DynamicToolProperties;
import in.sujeeth.mcpserver.model.ToolDefinition;
import io.modelcontextprotocol.spec.McpSchema;

@Service
public class ToolDefinitionAssembler {

    private static final Logger logger = LoggerFactory.getLogger(ToolDefinitionAssembler.class);
    private static final Pattern PLACEHOLDER_PATTERN = Pattern.compile("\\{([^}]+)}");

    private final DynamicToolProperties properties;

    public ToolDefinitionAssembler(DynamicToolProperties properties) {
        this.properties = properties;
    }

    public List<ToolDefinition> assemble() {
        Map<String, ToolDefinition> merged = new LinkedHashMap<>();

        if (!CollectionUtils.isEmpty(properties.getTools())) {
            for (DynamicToolProperties.Tool configuredTool : properties.getTools()) {
                ToolDefinition tool = createToolFromConfig(configuredTool);
                merged.put(tool.name(), tool);
            }
        }

        if (merged.isEmpty()) {
            logger.warn("No tools configured. Set dynamic.tools.tools to register MCP tools.");
        }

        return new ArrayList<>(merged.values());
    }

    private ToolDefinition createToolFromConfig(DynamicToolProperties.Tool config) {
        if (!StringUtils.hasText(config.getName())) {
            throw new IllegalStateException("Tool name must be provided for all dynamic.tools.tools entries");
        }
        if (!StringUtils.hasText(config.getMethod())) {
            throw new IllegalStateException("Tool method must be provided for tool: " + config.getName());
        }
        if (!StringUtils.hasText(config.getUrl())) {
            throw new IllegalStateException("Tool url must be provided for tool: " + config.getName());
        }

        Set<String> placeholders = extractPlaceholders(config.getUrl());
        Map<String, Object> propertiesMap = new LinkedHashMap<>();
        for (String placeholder : placeholders) {
            propertiesMap.put(placeholder, Map.of(
                    "type", "string",
                    "description", "Value for URL placeholder: " + placeholder));
        }

        McpSchema.JsonSchema schema = new McpSchema.JsonSchema(
                "object",
                propertiesMap,
                placeholders.isEmpty() ? List.of() : new ArrayList<>(placeholders),
                null,
                null,
                null);

        String description = StringUtils.hasText(config.getDescription())
                ? config.getDescription()
                : config.getMethod().toUpperCase() + " " + config.getUrl();

        return new ToolDefinition(
                config.getName(),
                description,
                config.getMethod().toUpperCase(),
                config.getUrl(),
                schema);
    }

    private Set<String> extractPlaceholders(String url) {
        Set<String> placeholders = new LinkedHashSet<>();
        Matcher matcher = PLACEHOLDER_PATTERN.matcher(url);
        while (matcher.find()) {
            placeholders.add(matcher.group(1));
        }
        return placeholders;
    }
}
