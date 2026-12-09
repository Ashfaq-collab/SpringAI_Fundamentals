package com.example.Spring_ai_learning.Service;

import com.example.Spring_ai_learning.dto.ConceptExplanation;
import com.example.Spring_ai_learning.prompt.JavaTutorPrompt;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Service
public class AIService {

    private final ChatClient chatClient;
    private final JavaTutorPrompt javaTutorPrompt;
    private final ChatClient memoryChatClient;
    private final EmbeddingModel embeddingModel;


    public AIService(
            @Qualifier("chatClient") ChatClient chatClient,
            @Qualifier("memoryChatClient") ChatClient memoryChatClient,
            JavaTutorPrompt javaTutorPrompt,
            EmbeddingModel embeddingModel) {
        this.chatClient = chatClient;
        this.memoryChatClient = memoryChatClient;
        this.javaTutorPrompt = javaTutorPrompt;
        this.embeddingModel = embeddingModel;
    }

    public ConceptExplanation explainConceptStructured(
            String language,
            String concept) {

        return chatClient.prompt()
                .user("""
                    Explain %s in %s.

                    Include:
                    - The concept name
                    - A clear definition
                    - Three important key points
                    - A practical code example
                    """.formatted(concept, language))
                .call()
                .entity(ConceptExplanation.class);
    }
    public Flux<String> explainConceptStream(
            String language,
            String concept) {

        String prompt = javaTutorPrompt.createPrompt(
                language,
                concept
        );

        return chatClient.prompt()
                .user(prompt)
                .stream()
                .content();
    }
    public String chat(String conversationId, String question) {

        return memoryChatClient.prompt()
                .user(question)
                .advisors(SessionAdvisors.session(conversationId))
                .call()
                .content();
    }
    public float[] generateEmbedding(String text) {

        return embeddingModel.embed(text);
    }
}
