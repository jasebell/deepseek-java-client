package com.jasonbelldata.deepseek;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class DeepSeekClient {
    private static final String API_URL = "https://api.deepseek.com/v1/chat/completions";
    private final String apiKey;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public DeepSeekClient(String apiKey) {
        this.apiKey = apiKey;
        this.httpClient = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_2)
                .connectTimeout(Duration.ofSeconds(30))
                .build();
        this.objectMapper = new ObjectMapper();
    }

    public ResponseModel sendRequest(RequestModel request) throws Exception {
        // Convert request to JSON
        String requestBody = objectMapper.writeValueAsString(request);

        // Build HTTP request
        HttpRequest httpRequest = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .timeout(Duration.ofMinutes(2))
                .build();

        // Send request and get response
        HttpResponse<String> httpResponse = httpClient.send(
                httpRequest,
                HttpResponse.BodyHandlers.ofString()
        );

        // Check response status
        if (httpResponse.statusCode() != 200) {
            throw new RuntimeException(
                    "API request failed with status code: " + httpResponse.statusCode() +
                    ", body: " + httpResponse.body()
            );
        }

        // Parse JSON response
        return objectMapper.readValue(httpResponse.body(), ResponseModel.class);
    }
}
