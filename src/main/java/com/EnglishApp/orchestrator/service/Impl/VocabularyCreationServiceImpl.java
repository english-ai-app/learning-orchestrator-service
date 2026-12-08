package com.EnglishApp.orchestrator.service.Impl;

import com.EnglishApp.orchestrator.domain.dto.ActionType;
import com.EnglishApp.orchestrator.domain.dto.CreateVocabularyRequest;
import com.EnglishApp.orchestrator.domain.dto.CreateVocabularyResponse;
import com.EnglishApp.orchestrator.service.VocabularyCreationService;
import com.EnglishApp.orchestrator.service.TranslationVocabularyValidator;
import com.EnglishApp.orchestrator.tramsaga.SagaCompletableTable;
import com.EnglishApp.orchestrator.tramsaga.state.VocabularyCreationState;
import com.EnglishApp.orchestrator.tramsaga.VocabularyCreationSaga;
import io.eventuate.tram.sagas.orchestration.SagaInstance;
import io.eventuate.tram.sagas.orchestration.SagaInstanceFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
public class VocabularyCreationServiceImpl implements VocabularyCreationService {
    private final VocabularyCreationSaga vocabularyCreationSaga;
    private final SagaInstanceFactory sagaInstanceFactory;
    private final SagaCompletableTable completableTable;
    private final TranslationVocabularyValidator translationValidator;

    @Override
    public CompletableFuture<CreateVocabularyResponse> create(CreateVocabularyRequest request) {
        VocabularyCreationState state = new VocabularyCreationState(request);
        if (!state.requiresAiGeneration()) {
            translationValidator.validate(request);
            state.setDistractorWords(String.join(", ", request.getDistractorWords()));
            state.setWordFormDistractorWords(String.join(", ", request.getWordFormDistractorWords()));
            state.setSynonyms(String.join(", ", request.getSynonyms()));
        }
        CompletableFuture<CreateVocabularyResponse> future = new CompletableFuture<>();
        try {
            SagaInstance saga = sagaInstanceFactory.create(vocabularyCreationSaga, state);
            completableTable.put(ActionType.VOCABULARY, saga.getId(), future);
            future.whenComplete((ignored, error) -> completableTable.remove(ActionType.VOCABULARY, saga.getId()));
            log.info("Vocabulary creation saga started sagaId={} source={} userId={} collectionId={}",
                    saga.getId(), request.getSource(), request.getUserId(), request.getCollectionId());
        } catch (RuntimeException exception) {
            log.error("Could not start vocabulary creation saga source={} userId={} collectionId={}",
                    request.getSource(), request.getUserId(), request.getCollectionId(), exception);
            future.completeExceptionally(exception);
        }
        return future;
    }
}
