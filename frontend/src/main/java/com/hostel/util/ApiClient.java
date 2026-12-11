package com.hostel.util;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class ApiClient {
    private static final String BASE_URL = "http://localhost:5000/api/v1";
    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();
    public static final ObjectMapper MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    public static <T> T get(String path, Class<T> responseType) throws IOException, InterruptedException {
        HttpRequest request = buildRequest(path).GET().build();
        return send(request, responseType);
    }

    public static <T> T getList(String path, TypeReference<T> typeRef) throws IOException, InterruptedException {
        HttpRequest request = buildRequest(path).GET().build();
        HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
        checkStatus(response);
        return MAPPER.readValue(response.body(), typeRef);
    }

    public static <T> T post(String path, Object body, Class<T> responseType) throws IOException, InterruptedException {
        String json = MAPPER.writeValueAsString(body);
        HttpRequest request = buildRequest(path)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
        return send(request, responseType);
    }

    public static <T> T patch(String path, Object body, Class<T> responseType) throws IOException, InterruptedException {
        String json = MAPPER.writeValueAsString(body);
        HttpRequest request = buildRequest(path)
                .header("Content-Type", "application/json")
                .method("PATCH", HttpRequest.BodyPublishers.ofString(json))
                .build();
        return send(request, responseType);
    }

    public static <T> T delete(String path, Class<T> responseType) throws IOException, InterruptedException {
        HttpRequest request = buildRequest(path).DELETE().build();
        return send(request, responseType);
    }

    private static HttpRequest.Builder buildRequest(String path) {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + path))
                .timeout(Duration.ofSeconds(15));
        if (SessionManager.getJwtToken() != null) {
            builder.header("Authorization", "Bearer " + SessionManager.getJwtToken());
        }
        return builder;
    }

    private static <T> T send(HttpRequest request, Class<T> responseType) throws IOException, InterruptedException {
        HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
        checkStatus(response);
        if (responseType == Void.class) {
            return null;
        }
        return MAPPER.readValue(response.body(), responseType);
    }

    private static void checkStatus(HttpResponse<String> response) throws IOException {
        if (response.statusCode() >= 400) {
            String message = "HTTP " + response.statusCode();
            try {
                JsonNode node = MAPPER.readTree(response.body());
                if (node.has("error")) {
                    message = node.get("error").asText();
                }
            } catch (Exception ignored) {
            }
            throw new IOException(message);
        }
    }
}
