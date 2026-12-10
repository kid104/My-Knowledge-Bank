package com.example.knowledge_bank_backend.ai.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import java.util.Map;

@Component
public class OllamaAiProvider {
    private final RestClient client;
    private final String defaultModel;
    public OllamaAiProvider(@Value("${knowledge-bank.ai.ollama.base-url:http://localhost:11434}") String baseUrl,
                            @Value("${knowledge-bank.ai.ollama.model:qwen3:4b}") String defaultModel) {
        this.client = RestClient.builder().baseUrl(baseUrl).build();
        this.defaultModel = defaultModel;
    }
    public String generate(String prompt, String requestedModel) {
        String model = (requestedModel == null || requestedModel.isBlank()) ? defaultModel : requestedModel;
        Map<?,?> response = client.post().uri("/api/generate").contentType(MediaType.APPLICATION_JSON)
            .body(Map.of("model", model, "prompt", prompt, "stream", false))
            .retrieve().body(Map.class);
        if (response == null || response.get("response") == null) throw new IllegalStateException("Ollama returned an empty response.");
        return response.get("response").toString();
    }
    public String defaultModel() { return defaultModel; }
}
