package in.sujeeth.mcpserver.service;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class RestToolAdapter {

    private static final Pattern PLACEHOLDER_PATTERN = Pattern.compile("\\{([^}]+)}");

    private final RestClient restClient;

    public RestToolAdapter(RestClient restClient) {
        this.restClient = restClient;
    }

    public String execute(String method, String urlTemplate, Map<String, Object> arguments) {
        HttpMethod httpMethod = HttpMethod.valueOf(method.toUpperCase());
        URI uri = buildUri(urlTemplate, arguments);

        if (httpMethod == HttpMethod.GET || httpMethod == HttpMethod.DELETE || httpMethod == HttpMethod.HEAD
                || httpMethod == HttpMethod.OPTIONS) {
            return restClient.method(httpMethod)
                    .uri(uri)
                    .retrieve()
                    .body(String.class);
        }

        Object body = arguments.get("body");
        if (body == null) {
            body = Map.of();
        }

        return restClient.method(httpMethod)
                .uri(uri)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(String.class);
    }

    private URI buildUri(String urlTemplate, Map<String, Object> arguments) {
        Map<String, Object> uriVariables = new HashMap<>();
        Matcher matcher = PLACEHOLDER_PATTERN.matcher(urlTemplate);
        while (matcher.find()) {
            String variable = matcher.group(1);
            if (arguments.containsKey(variable)) {
                uriVariables.put(variable, arguments.get(variable));
            }
        }

        return UriComponentsBuilder
                .fromUriString(urlTemplate)
                .buildAndExpand(uriVariables)
                .encode()
                .toUri();
    }
}
