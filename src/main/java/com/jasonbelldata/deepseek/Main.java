package com.jasonbelldata.deepseek;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        try {
            // Get API key from environment variable
            String apiKey = System.getenv("DEEPSEEK_API_KEY");
 
            if (apiKey == null || apiKey.isEmpty()) {
                System.err.println("Error: DEEPSEEK_API_KEY environment variable is not set");
                System.err.println("Please set it with: export DEEPSEEK_API_KEY=your_api_key_here");
                System.exit(1);
            }

            // Create DeepSeek client
            DeepSeekClient client = new DeepSeekClient(apiKey);

            // Create request
            RequestModel request = new RequestModel(
                    "deepseek-chat",
                    List.of(
                            new RequestModel.Message("system", "You are a helpful assistant."),
                            new RequestModel.Message("user", "What is the capital of France?")
                    ),
                    false
            );

            System.out.println("Sending request to DeepSeek API...");

            // Send request and get response
            ResponseModel response = client.sendRequest(request);

            // Display response
            System.out.println("\n=== Response ===");
            System.out.println("ID: " + response.getId());
            System.out.println("Model: " + response.getModel());
            System.out.println("\nAssistant's reply:");
            if (response.getChoices() != null && !response.getChoices().isEmpty()) {
                String content = response.getChoices().get(0).getMessage().getContent();
                System.out.println(content);
            }

            // Display usage statistics
            if (response.getUsage() != null) {
                System.out.println("\n=== Token Usage ===");
                System.out.println("Prompt tokens: " + response.getUsage().getPromptTokens());
                System.out.println("Completion tokens: " + response.getUsage().getCompletionTokens());
                System.out.println("Total tokens: " + response.getUsage().getTotalTokens());
            }

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}
