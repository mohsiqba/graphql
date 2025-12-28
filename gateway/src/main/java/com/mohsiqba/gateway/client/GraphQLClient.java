package com.mohsiqba.gateway.client;

import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

/**
 * ============================================================================
 * CONCEPT: GraphQL Client for Subgraph Communication
 * ============================================================================
 * 
 * The Gateway uses this client to send GraphQL queries to subgraph services.
 * 
 * How it works:
 * 1. Gateway receives a query from client
 * 2. Gateway determines which subgraph(s) need to be called
 * 3. Gateway sends GraphQL queries to subgraphs via HTTP POST
 * 4. Gateway aggregates responses and returns to client
 * 
 * ============================================================================
 */
@Component
public class GraphQLClient {

    private final WebClient webClient;

    public GraphQLClient(WebClient webClient) {
        this.webClient = webClient;
    }

    /**
     * Execute a GraphQL query against a subgraph service
     * 
     * @param url The GraphQL endpoint URL
     * @param query The GraphQL query string
     * @param variables Query variables (optional)
     * @return The response data as a Map
     */
    public Map<String, Object> execute(String url, String query, Map<String, Object> variables) {
        System.out.println("🌐 Gateway calling: " + url);
        System.out.println("📝 Query: " + query.substring(0, Math.min(100, query.length())) + "...");

        Map<String, Object> requestBody = Map.of(
            "query", query,
            "variables", variables != null ? variables : Map.of()
        );

        @SuppressWarnings("unchecked")
        Map<String, Object> response = webClient.post()
            .uri(url)
            .header("Content-Type", "application/json")
            .bodyValue(requestBody)
            .retrieve()
            .bodyToMono(Map.class)
            .block();

        if (response != null && response.containsKey("errors")) {
            System.err.println("⚠️ GraphQL errors: " + response.get("errors"));
        }

        return response;
    }

    /**
     * Execute query and extract data field
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> executeAndGetData(String url, String query, Map<String, Object> variables) {
        Map<String, Object> response = execute(url, query, variables);
        if (response != null && response.containsKey("data")) {
            return (Map<String, Object>) response.get("data");
        }
        return Map.of();
    }

    /**
     * Execute query and extract a specific field as a list
     */
    @SuppressWarnings("unchecked")
    public <T> List<T> executeAndGetList(String url, String query, String fieldName) {
        Map<String, Object> data = executeAndGetData(url, query, null);
        if (data.containsKey(fieldName)) {
            return (List<T>) data.get(fieldName);
        }
        return List.of();
    }

    /**
     * Execute query and extract a specific field as a single object
     */
    @SuppressWarnings("unchecked")
    public <T> T executeAndGetObject(String url, String query, String fieldName, Map<String, Object> variables) {
        Map<String, Object> data = executeAndGetData(url, query, variables);
        if (data.containsKey(fieldName)) {
            return (T) data.get(fieldName);
        }
        return null;
    }
}

