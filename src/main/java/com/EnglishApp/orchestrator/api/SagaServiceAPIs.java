package com.EnglishApp.orchestrator.api;

import com.EnglishApp.orchestrator.domain.dto.DetectImageResponse;
import com.EnglishApp.orchestrator.domain.dto.ImageVocabularyDTO;
import com.EnglishApp.orchestrator.domain.dto.ManualVocabularyDTO;
import com.EnglishApp.orchestrator.domain.dto.ManualVocabularyResponse;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

import java.util.concurrent.CompletableFuture;

//@Api(value = "Saga API", description = "Saga Service API")
@RequestMapping(value = "saga")
public interface SagaServiceAPIs {
    @PostMapping(value = "image-vocabulary",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    CompletableFuture<DetectImageResponse> detectImage(@Valid @RequestBody ImageVocabularyDTO request);

    @PostMapping(value = "manual-vocabulary",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    CompletableFuture<ManualVocabularyResponse> addManualVocabulary(@Valid @RequestBody ManualVocabularyDTO request);

        @PostMapping(value = "manual-vocabulary/{userVocabularyId}/media",
                        consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
        void uploadManualVocabularyImage(@PathVariable Long userVocabularyId,
                                                                         @RequestParam Long userId,
                                                                         @RequestPart("file") MultipartFile file);
}
