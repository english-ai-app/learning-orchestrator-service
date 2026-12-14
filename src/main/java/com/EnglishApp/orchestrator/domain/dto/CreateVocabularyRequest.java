package com.EnglishApp.orchestrator.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateVocabularyRequest {
    private Long userId;
    @NotBlank private String wordText;
    private String meaningVi;
    private String definition;
    private String dictionaryDefinition;
    private String ipa;
    private String partOfSpeech;
    private String wordForm;
    private String wordFormType;
    private List<String> distractorWords;
    private List<String> wordFormDistractorWords;
    private List<String> synonyms;
    private String audioUrl;
    private String imageUrl;
    @NotNull
    private List<VocabularyExampleInput> exampleSentences;
    @NotBlank
    private String source;
    @NotNull(message = "collectionId is required")
    private Long collectionId;
    private List<@NotNull @Positive Long> collectionIds;
    private ActionUserDTO actionUser;
}
