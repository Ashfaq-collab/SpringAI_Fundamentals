package com.example.Spring_ai_learning.dto;

import java.util.List;

public record ConceptExplanation(
        String concept,
        String definition,
        List<String> keyPoints,
        String javaExample
) {
}
