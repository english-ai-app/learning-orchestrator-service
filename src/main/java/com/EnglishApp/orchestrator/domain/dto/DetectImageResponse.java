package com.EnglishApp.orchestrator.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DetectImageResponse {
    private boolean success;
    private String message;
    private String sagaId;
    private List<DetectedLabelDTO> labels;
    private List<VocabularyDTO> vocabularies;
    private List<Long> addedWordIds;
}
