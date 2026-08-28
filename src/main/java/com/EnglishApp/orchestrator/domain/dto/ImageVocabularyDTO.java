package com.EnglishApp.orchestrator.domain.dto;

import lombok.Data;

@Data
public class ImageVocabularyDTO {
    private Long userId;
    private String imageUrl;
    private Long detectionJobId;
    private boolean detectionCompleted;
}
