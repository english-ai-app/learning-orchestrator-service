package com.EnglishApp.orchestrator.controller;

import com.EnglishApp.orchestrator.api.SagaServiceAPIs;
import com.EnglishApp.orchestrator.domain.dto.DetectImageResponse;
import com.EnglishApp.orchestrator.domain.dto.ImageVocabularyDTO;
import com.EnglishApp.orchestrator.domain.dto.ManualVocabularyDTO;
import com.EnglishApp.orchestrator.domain.dto.ManualVocabularyResponse;
import com.EnglishApp.orchestrator.service.DetectImageService;
import com.EnglishApp.orchestrator.service.ManualVocabularyService;
import com.EnglishApp.orchestrator.service.ManualVocabularyMediaService;
import org.springframework.web.multipart.MultipartFile;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.CompletableFuture;

import static java.util.concurrent.TimeUnit.MILLISECONDS;

@Slf4j
@RestController
@RequiredArgsConstructor
public class SagaServiceController implements SagaServiceAPIs {
    private final DetectImageService detectImageService;
    private final ManualVocabularyService manualVocabularyService;
    private final ManualVocabularyMediaService manualVocabularyMediaService;

    @Value("${spring.mvc.async.request-timeout:60000}")
    private int timeout;

    @Override
    public CompletableFuture<DetectImageResponse> detectImage(ImageVocabularyDTO request) {
        log.info("saga_api_detect_image_request userId={} source={} fileName={} contentType={} base64Bytes={}",
                request.getUserId(),
                request.getImageUrl() == null || request.getImageUrl().isBlank() ? "base64" : "url",
                request.getImageFileName(),
                request.getImageContentType(),
                request.getImageBase64() == null ? 0 : request.getImageBase64().length());
        return detectImageService.detectImage(request).orTimeout(timeout, MILLISECONDS);
    }

    @Override
    public CompletableFuture<ManualVocabularyResponse> addManualVocabulary(ManualVocabularyDTO request) {
        return manualVocabularyService.add(request).orTimeout(timeout, MILLISECONDS);
    }

    @Override
    public void uploadManualVocabularyImage(Long userVocabularyId, Long userId, MultipartFile file) {
        manualVocabularyMediaService.upload(userVocabularyId, userId, file);
    }
}
