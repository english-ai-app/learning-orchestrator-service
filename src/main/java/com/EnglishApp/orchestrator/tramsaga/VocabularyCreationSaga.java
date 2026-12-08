package com.EnglishApp.orchestrator.tramsaga;

import com.EnglishApp.orchestrator.proxy.VocabularyContentProxy;
import com.EnglishApp.orchestrator.proxy.VocabularyLearningProxy;
import com.EnglishApp.orchestrator.proxy.AIServiceProxy;
import com.EnglishApp.orchestrator.domain.dto.ActionType;
import com.EnglishApp.orchestrator.domain.dto.CreateVocabularyResponse;
import com.EnglishApp.orchestrator.tramsaga.state.VocabularyCreationState;
import io.eventuate.tram.sagas.orchestration.SagaDefinition;
import io.eventuate.tram.sagas.simpledsl.SimpleSaga;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import com.EnglishApp.orchestrator.domain.message.content.CreateVocabularyFail;
import com.EnglishApp.orchestrator.domain.message.content.CreateVocabularySuccess;
import com.EnglishApp.orchestrator.domain.message.learning.CreateUserVocabularyFail;
import com.EnglishApp.orchestrator.domain.message.learning.CreateUserVocabularySuccess;
import com.EnglishApp.orchestrator.domain.message.AI.GenerateDictionaryMeaningFail;
import com.EnglishApp.orchestrator.domain.message.AI.GenerateDictionaryMeaningSuccess;

@Component
@Slf4j
public class VocabularyCreationSaga implements SimpleSaga<VocabularyCreationState> {
    private final SagaDefinition<VocabularyCreationState> definition;
    private final SagaCompletableTable completableTable;

    public VocabularyCreationSaga(AIServiceProxy ai, VocabularyContentProxy content, VocabularyLearningProxy learning,
                                SagaCompletableTable completableTable) {
        this.completableTable = completableTable;
        definition = step()
                .invokeParticipant(VocabularyCreationState::requiresAiGeneration,
                        ai.generateDictionaryMeaning, VocabularyCreationState::makeGenerateDictionaryMeaningCommand)
                .onReply(GenerateDictionaryMeaningSuccess.class, VocabularyCreationState::onDictionaryMeaningGenerated)
                .onReply(GenerateDictionaryMeaningFail.class, VocabularyCreationState::onDictionaryMeaningGenerationFailed)
                .step()
                .invokeParticipant(content.create, VocabularyCreationState::makeContentCommand)
                .onReply(CreateVocabularySuccess.class, VocabularyCreationState::contentSuccess)
                .onReply(CreateVocabularyFail.class, VocabularyCreationState::contentFailure)
                .withCompensation(content.rollback, VocabularyCreationState::rollbackContent)
                .step()
                .invokeParticipant(learning.create, VocabularyCreationState::makeLearningCommand)
                .onReply(CreateUserVocabularySuccess.class, VocabularyCreationState::learningSuccess)
                .onReply(CreateUserVocabularyFail.class, VocabularyCreationState::learningFailure)
                .withCompensation(learning.rollback, VocabularyCreationState::rollbackLearning)
                .build();
    }

    @Override
    public SagaDefinition<VocabularyCreationState> getSagaDefinition() {
        return definition;
    }

    @Override
    public void onSagaCompletedSuccessfully(String sagaId, VocabularyCreationState state) {
        log.info("Vocabulary creation saga completed sagaId={} wordId={} userVocabularyId={}",
                sagaId, state.getWordId(), state.getUserVocabularyId());
        complete(sagaId, CreateVocabularyResponse.builder().success(true).wordId(state.getWordId())
                .userVocabularyId(state.getUserVocabularyId()).message("Vocabulary added").build());
    }

    @Override
    public void onSagaRolledBack(String sagaId, VocabularyCreationState state) {
        log.error("Vocabulary creation saga rolled back sagaId={} errorCode={} errorMessage={}",
                sagaId, state.getErrorCode(), state.getErrorMessage());
        completeExceptionally(sagaId, new IllegalStateException(
                state.getErrorMessage() == null ? "Vocabulary could not be added" : state.getErrorMessage()));
    }

    @SuppressWarnings("unchecked")
    private void complete(String sagaId, CreateVocabularyResponse response) {
        java.util.concurrent.CompletableFuture<CreateVocabularyResponse> future =
                (java.util.concurrent.CompletableFuture<CreateVocabularyResponse>) completableTable.get(ActionType.VOCABULARY, sagaId);
        if (future != null) future.complete(response);
    }

    private void completeExceptionally(String sagaId, RuntimeException exception) {
        java.util.concurrent.CompletableFuture<?> future = completableTable.get(ActionType.VOCABULARY, sagaId);
        if (future != null) future.completeExceptionally(exception);
    }
}
