package com.EnglishApp.orchestrator.service.Impl;

import com.EnglishApp.orchestrator.service.ManualVocabularyMediaService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
@RequiredArgsConstructor
public class ManualVocabularyMediaServiceImpl implements ManualVocabularyMediaService {
    private final RestClient.Builder restClientBuilder;

    @Value("${learning-service.base-url:http://localhost:9008}")
    private String learningServiceBaseUrl;

    @Override
    public void upload(Long userVocabularyId, Long userId, MultipartFile file) {
        if (file == null || file.isEmpty()) throw new IllegalArgumentException("image file is required");
        try {
            ByteArrayResource resource = new ByteArrayResource(file.getBytes()) {
                @Override public String getFilename() { return file.getOriginalFilename(); }
            };
            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("userId", userId.toString());
            body.add("file", resource);
            restClientBuilder.baseUrl(learningServiceBaseUrl).build()
                    .post()
                    .uri("/api/learning/user-vocabularies/{id}/media", userVocabularyId)
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .body(body)
                    .retrieve()
                    .toBodilessEntity();
        } catch (IOException exception) {
            throw new IllegalStateException("Could not read image", exception);
        }
    }
}
