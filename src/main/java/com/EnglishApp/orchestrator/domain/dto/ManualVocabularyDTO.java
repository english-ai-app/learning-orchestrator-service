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
public class ManualVocabularyDTO {
    private Long userId;
    @NotBlank private String wordText;
    @NotBlank private String meaningVi;
    private String exampleSentence;
    private String exampleTranslation;
    private String source;
    private Long collectionId;
}
