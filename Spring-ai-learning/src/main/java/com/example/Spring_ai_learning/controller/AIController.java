package com.example.Spring_ai_learning.controller;

import com.example.Spring_ai_learning.Service.AIService;
import com.example.Spring_ai_learning.dto.ConceptExplanation;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AIController {

    private final AIService aiService;

    public AIController(AIService aiService) {
        this.aiService = aiService;
    }

    @PostMapping("/explain/structured")
    public ConceptExplanation explainStructured(
            @RequestBody Map<String, String> request) {

        String language = request.get("language");
        String concept = request.get("concept");

        return aiService.explainConceptStructured(
                language,
                concept
        );
    }
    @PostMapping(
            value = "/explain/stream",
            produces = MediaType.TEXT_EVENT_STREAM_VALUE
    )
    public Flux<String> explainStream(
            @RequestBody Map<String, String> request) {

        String language = request.get("language");
        String concept = request.get("concept");

        return aiService.explainConceptStream(
                language,
                concept
        );
    }
    @PostMapping("/chat")
    public Map<String, String> chat(
            @RequestBody Map<String, String> request) {

        String conversationId = request.get("conversationId");
        String question = request.get("question");

        String answer = aiService.chat(
                conversationId,
                question
        );

        return Map.of("answer", answer);
    }
    @PostMapping
    public Map<String, Object> generate(
            @RequestBody Map<String, String> request) {

        String text = request.get("text");

        float[] embedding =
                aiService.generateEmbedding(text);

        return Map.of(
                "dimensions", embedding.length,
                "embedding", embedding
        );
    }
}
