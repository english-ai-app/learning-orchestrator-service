package com.EnglishApp.orchestrator.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VocabularyExampleInput {
    private String sentence;
    private String translation;
    private String audioUrl;
    private String sourceType;
}
