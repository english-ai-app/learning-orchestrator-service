package com.EnglishApp.orchestrator.service;

import com.EnglishApp.orchestrator.domain.dto.CreateVocabularyRequest;
import com.EnglishApp.orchestrator.domain.dto.CreateVocabularyResponse;
import java.util.concurrent.CompletableFuture;

public interface VocabularyCreationService {
    CompletableFuture<CreateVocabularyResponse> create(CreateVocabularyRequest request);
}
