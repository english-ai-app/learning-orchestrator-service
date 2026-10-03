package com.EnglishApp.orchestrator.service.Impl;

import com.EnglishApp.orchestrator.domain.dto.ActionType;
import com.EnglishApp.orchestrator.domain.dto.ManualVocabularyDTO;
import com.EnglishApp.orchestrator.domain.dto.ManualVocabularyResponse;
import com.EnglishApp.orchestrator.service.ManualVocabularyService;
import com.EnglishApp.orchestrator.tramsaga.SagaCompletableTable;
import com.EnglishApp.orchestrator.tramsaga.state.ManualVocabularyState;
import com.EnglishApp.orchestrator.tramsaga.ManualVocabularySaga;
import io.eventuate.tram.sagas.orchestration.SagaInstance;
import io.eventuate.tram.sagas.orchestration.SagaInstanceFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
public class ManualVocabularyServiceImpl implements ManualVocabularyService {
    private final ManualVocabularySaga manualVocabularySaga;
    private final SagaInstanceFactory sagaInstanceFactory;
    private final SagaCompletableTable completableTable;

    @Override
    public CompletableFuture<ManualVocabularyResponse> add(ManualVocabularyDTO request) {
        CompletableFuture<ManualVocabularyResponse> future = new CompletableFuture<>();
        try {
            SagaInstance saga = sagaInstanceFactory.create(manualVocabularySaga, new ManualVocabularyState(request));
            completableTable.put(ActionType.MANUAL_VOCABULARY, saga.getId(), future);
            future.whenComplete((ignored, error) -> completableTable.remove(ActionType.MANUAL_VOCABULARY, saga.getId()));
        } catch (RuntimeException exception) {
            future.completeExceptionally(exception);
        }
        return future;
    }
}
