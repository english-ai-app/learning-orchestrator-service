package com.EnglishApp.orchestrator.service;

import com.EnglishApp.orchestrator.domain.dto.DetectImageResponse;
import com.EnglishApp.orchestrator.domain.dto.ImageVocabularyDTO;

import java.util.concurrent.CompletableFuture;

public interface DetectImageService {
    CompletableFuture<DetectImageResponse> detectImage(ImageVocabularyDTO request);
}
