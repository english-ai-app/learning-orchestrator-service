package com.EnglishApp.orchestrator.domain.dto;

import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertTrue;

class CreateVocabularyRequestValidationTest {
    @Test
    void requiresCollectionAndExampleListForEverySource() {
        var validator = Validation.buildDefaultValidatorFactory().getValidator();
        CreateVocabularyRequest request = CreateVocabularyRequest.builder()
                .wordText("home")
                .source("DICTIONARY")
                .build();

        Set<String> invalidProperties = validator.validate(request).stream()
                .map(violation -> violation.getPropertyPath().toString())
                .collect(Collectors.toSet());

        assertTrue(invalidProperties.contains("collectionId"));
        assertTrue(invalidProperties.contains("exampleSentences"));
    }

    @Test
    void acceptsEmptyExampleListWhenManualAiWillGenerateExamples() {
        var validator = Validation.buildDefaultValidatorFactory().getValidator();
        CreateVocabularyRequest request = CreateVocabularyRequest.builder()
                .wordText("home")
                .source("MANUAL")
                .collectionId(1L)
                .exampleSentences(java.util.List.of())
                .build();

        Set<String> invalidProperties = validator.validate(request).stream()
                .map(violation -> violation.getPropertyPath().toString())
                .collect(Collectors.toSet());

        assertTrue(!invalidProperties.contains("collectionId"));
        assertTrue(!invalidProperties.contains("exampleSentences"));
    }
}
