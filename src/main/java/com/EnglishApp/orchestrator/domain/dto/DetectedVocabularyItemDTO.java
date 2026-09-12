package com.EnglishApp.orchestrator.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DetectedVocabularyItemDTO {
    private String label;
    private double confidence;
    private DetectedLabelDTO.BoundingBoxDTO boundingBox;
    private Long wordId;
    private String word;
    private String ipa;
    private String vietnameseMeaning;
    private String partOfSpeech;
    private String example;
    private String audioUrl;
    private String cefr;
}
