package com.EnglishApp.orchestrator.api;

import com.EnglishApp.orchestrator.domain.dto.DetectImageResponse;
import com.EnglishApp.orchestrator.domain.dto.ImageVocabularyDTO;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.concurrent.CompletableFuture;

//@Api(value = "Saga API", description = "Saga Service API")
@RequestMapping(value = "saga")
public interface SagaServiceAPIs {
    @PostMapping(value = "image-vocabulary",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    CompletableFuture<DetectImageResponse> detectImage(@Valid @RequestBody ImageVocabularyDTO request);
}
