package com.EnglishApp.orchestrator.service.Impl;

import com.EnglishApp.orchestrator.domain.dto.ActionType;
import com.EnglishApp.orchestrator.domain.dto.CreateVocabularyRequest;
import com.EnglishApp.orchestrator.domain.dto.CreateVocabularyResponse;
import com.EnglishApp.orchestrator.service.VocabularyCreationService;
import com.EnglishApp.orchestrator.tramsaga.SagaCompletableTable;
import com.EnglishApp.orchestrator.tramsaga.state.VocabularyCreationState;
import com.EnglishApp.orchestrator.tramsaga.VocabularyCreationSaga;
import io.eventuate.tram.sagas.orchestration.SagaInstance;
import io.eventuate.tram.sagas.orchestration.SagaInstanceFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
public class VocabularyCreationServiceImpl implements VocabularyCreationService {
    private final VocabularyCreationSaga vocabularyCreationSaga;
    private final SagaInstanceFactory sagaInstanceFactory;
    private final SagaCompletableTable completableTable;

    @Override
    public CompletableFuture<CreateVocabularyResponse> create(CreateVocabularyRequest request) {
        CompletableFuture<CreateVocabularyResponse> future = new CompletableFuture<>();
        try {
            SagaInstance saga = sagaInstanceFactory.create(vocabularyCreationSaga, new VocabularyCreationState(request));
            completableTable.put(ActionType.VOCABULARY, saga.getId(), future);
            future.whenComplete((ignored, error) -> completableTable.remove(ActionType.VOCABULARY, saga.getId()));
        } catch (RuntimeException exception) {
            future.completeExceptionally(exception);
        }
        return future;
    }
}
