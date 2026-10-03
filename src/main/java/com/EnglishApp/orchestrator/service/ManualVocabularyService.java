package com.EnglishApp.orchestrator.service;

import com.EnglishApp.orchestrator.domain.dto.ManualVocabularyDTO;
import com.EnglishApp.orchestrator.domain.dto.ManualVocabularyResponse;
import java.util.concurrent.CompletableFuture;

public interface ManualVocabularyService {
    CompletableFuture<ManualVocabularyResponse> add(ManualVocabularyDTO request);
}
