package com.EnglishApp.orchestrator.controller;

import com.EnglishApp.orchestrator.common.DataUtil;
import com.EnglishApp.orchestrator.api.SagaServiceAPIs;
import com.EnglishApp.orchestrator.domain.dto.DetectImageResponse;
import com.EnglishApp.orchestrator.domain.dto.ImageVocabularyDTO;
import com.EnglishApp.orchestrator.domain.dto.ActionUserDTO;
import com.EnglishApp.orchestrator.domain.dto.CreateVocabularyRequest;
import com.EnglishApp.orchestrator.domain.dto.CreateVocabularyResponse;
import com.EnglishApp.orchestrator.service.DetectImageService;
import com.EnglishApp.orchestrator.service.VocabularyCreationService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.concurrent.CompletableFuture;

import static java.util.concurrent.TimeUnit.MILLISECONDS;

@Slf4j
@RestController
@RequiredArgsConstructor
public class SagaServiceController implements SagaServiceAPIs {
    private final DetectImageService detectImageService;
    private final VocabularyCreationService vocabularyCreationService;
    private final ObjectMapper objectMapper;

    @Value("${orchestrator.saga.response-timeout:30000}")
    private int timeout;

    @Value("${orchestrator.saga.vocabulary-response-timeout}")
    private int vocabularyTimeout;

    @Override
    public CompletableFuture<DetectImageResponse> detectImage(ImageVocabularyDTO request) {
        log.info("saga_api_detect_image_request userId={} source={} fileName={} contentType={} base64Bytes={}",
                request.getUserId(),
                DataUtil.isNullOrEmpty(request.getImageUrl()) ? "base64" : "url",
                request.getImageFileName(),
                request.getImageContentType(),
                request.getImageBase64() == null ? 0 : request.getImageBase64().length());
        return detectImageService.detectImage(request).orTimeout(timeout, MILLISECONDS);
    }

    @Override
    public CompletableFuture<CreateVocabularyResponse> createVocabulary(
            @Valid @RequestBody CreateVocabularyRequest request,
            @RequestHeader("X-Action-User") String actionUserHeader
    ) {
        ActionUserDTO actionUser = parseActionUser(actionUserHeader);
        request.setActionUser(actionUser);
        request.setUserId(actionUser.id());
        return vocabularyCreationService.create(request).orTimeout(vocabularyTimeout, MILLISECONDS);
    }

    private ActionUserDTO parseActionUser(String actionUserHeader) {
        try {
            ActionUserDTO actionUser = objectMapper.readValue(actionUserHeader, ActionUserDTO.class);
            if (actionUser.id() == null || DataUtil.isNullOrEmpty(actionUser.username())) {
                throw new IllegalArgumentException("Authenticated actor must include id and username");
            }
            return actionUser;
        } catch (JsonProcessingException | IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid authenticated actor header", exception);
        }
    }

}
