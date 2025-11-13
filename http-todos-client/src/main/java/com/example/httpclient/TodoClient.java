package com.example.httpclient;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Component
public class TodoClient {

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final String baseUrl = "https://jsonplaceholder.typicode.com";

    public TodoClient() {
        this.httpClient = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_2)
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        this.objectMapper = new ObjectMapper();
    }

    public void runDemo() {
        getTodos()
                .thenCompose(v -> createTodo())
                .thenCompose(v -> updateTodo())
                .thenCompose(v -> deleteTodo())
                .exceptionally(ex -> {
                    System.err.println("Error: " + ex.getMessage());
                    return null;
                })
                .join();
    }

    public CompletableFuture<Void> getTodos() {
        System.out.println("GET /todos");
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/todos"))
                .GET()
                .timeout(Duration.ofSeconds(10))
                .build();
        return httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8))
                .thenAccept(response -> {
                    System.out.println("Status: " + response.statusCode());
                    if (response.statusCode() != 200) {
                        System.err.println("Unexpected status code");
                        return;
                    }
                    try {
                        List<Todo> todos = objectMapper.readValue(response.body(), new TypeReference<List<Todo>>() {});
                        System.out.println("First five todos:");
                        for (int i = 0; i < Math.min(5, todos.size()); i++) {
                            Todo t = todos.get(i);
                            System.out.println(t.getId() + " - " + t.getTitle());
                        }
                    } catch (Exception e) {
                        System.err.println("Failed to parse JSON: " + e.getMessage());
                    }
                })
                .exceptionally(ex -> {
                    System.err.println("GET /todos failed: " + ex.getMessage());
                    return null;
                });
    }

    public CompletableFuture<Void> createTodo() {
        System.out.println();
        System.out.println("POST /todos");
        try {
            JsonNode requestBody = objectMapper.createObjectNode()
                    .put("title", "New async todo")
                    .put("completed", false);
            String json = objectMapper.writeValueAsString(requestBody);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/todos"))
                    .header("Content-Type", "application/json; charset=utf-8")
                    .POST(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8))
                    .timeout(Duration.ofSeconds(10))
                    .build();
            return httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8))
                    .thenAccept(response -> {
                        System.out.println("Status: " + response.statusCode());
                        System.out.println("Response body:");
                        System.out.println(response.body());
                    })
                    .exceptionally(ex -> {
                        System.err.println("POST /todos failed: " + ex.getMessage());
                        return null;
                    });
        } catch (Exception e) {
            System.err.println("Failed to create JSON body: " + e.getMessage());
            return CompletableFuture.completedFuture(null);
        }
    }

    public CompletableFuture<Void> updateTodo() {
        System.out.println();
        System.out.println("PUT /todos/1");
        try {
            JsonNode requestBody = objectMapper.createObjectNode()
                    .put("id", 1)
                    .put("title", "Updated async todo")
                    .put("completed", true);
            String json = objectMapper.writeValueAsString(requestBody);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/todos/1"))
                    .header("Content-Type", "application/json; charset=utf-8")
                    .PUT(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8))
                    .timeout(Duration.ofSeconds(10))
                    .build();
            return httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8))
                    .thenAccept(response -> {
                        System.out.println("Status: " + response.statusCode());
                        System.out.println("Response body:");
                        System.out.println(response.body());
                    })
                    .exceptionally(ex -> {
                        System.err.println("PUT /todos/1 failed: " + ex.getMessage());
                        return null;
                    });
        } catch (Exception e) {
            System.err.println("Failed to create JSON body: " + e.getMessage());
            return CompletableFuture.completedFuture(null);
        }
    }

    public CompletableFuture<Void> deleteTodo() {
        System.out.println();
        System.out.println("DELETE /todos/1");
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/todos/1"))
                .DELETE()
                .timeout(Duration.ofSeconds(10))
                .build();
        return httpClient.sendAsync(request, HttpResponse.BodyHandlers.discarding())
                .thenAccept(response -> {
                    System.out.println("Status: " + response.statusCode());
                })
                .exceptionally(ex -> {
                    System.err.println("DELETE /todos/1 failed: " + ex.getMessage());
                    return null;
                });
    }
}
