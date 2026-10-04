package com.EnglishApp.orchestrator.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateVocabularyResponse {
    private boolean success;
    private Long wordId;
    private Long userVocabularyId;
    private String message;
}
