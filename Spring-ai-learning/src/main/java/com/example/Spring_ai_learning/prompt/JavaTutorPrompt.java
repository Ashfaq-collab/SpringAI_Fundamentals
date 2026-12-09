package com.example.Spring_ai_learning.prompt;

import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.stereotype.Component;
import java.util.Map;

@Component
public class JavaTutorPrompt {

    public PromptTemplate createTemplate() {

        String template = """
                You are an experienced programming tutor.

                Explain {concept} in {language}.

                Follow these rules:
                1. Use simple English.
                2. Explain step by step.
                3. Include a practical code example.
                4. Assume the learner is a beginner.
                """;

        return new PromptTemplate(template);
    }

    public String createPrompt(String language, String concept) {

        return createTemplate()
                .render(Map.of(
                        "language", language,
                        "concept", concept
                ));
    }
}
