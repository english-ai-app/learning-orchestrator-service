package com.EnglishApp.orchestrator.domain.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateVocabularyRequest {
    private Long userId;
    @NotBlank private String wordText;
    private String meaningVi;
    private String definition;
    private String ipa;
    private String partOfSpeech;
    private String exampleSentence;
    private String exampleTranslation;
    private String exampleSentence2;
    private String exampleTranslation2;
    private String type;
    private String source;
    private Long collectionId;
}
