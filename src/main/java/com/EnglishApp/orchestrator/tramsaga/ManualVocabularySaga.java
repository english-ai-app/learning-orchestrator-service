package com.EnglishApp.orchestrator.tramsaga;

import com.EnglishApp.orchestrator.proxy.ManualVocabularyContentProxy;
import com.EnglishApp.orchestrator.proxy.ManualVocabularyLearningProxy;
import com.EnglishApp.orchestrator.domain.dto.ActionType;
import com.EnglishApp.orchestrator.domain.dto.ManualVocabularyResponse;
import com.EnglishApp.orchestrator.tramsaga.state.ManualVocabularyState;
import io.eventuate.tram.sagas.orchestration.SagaDefinition;
import io.eventuate.tram.sagas.simpledsl.SimpleSaga;
import org.springframework.stereotype.Component;

import com.EnglishApp.orchestrator.domain.message.content.CreateManualVocabularyFail;
import com.EnglishApp.orchestrator.domain.message.content.CreateManualVocabularySuccess;
import com.EnglishApp.orchestrator.domain.message.learning.CreateUserVocabularyFail;
import com.EnglishApp.orchestrator.domain.message.learning.CreateUserVocabularySuccess;

@Component
public class ManualVocabularySaga implements SimpleSaga<ManualVocabularyState> {
    private final SagaDefinition<ManualVocabularyState> definition;
    private final SagaCompletableTable completableTable;

    public ManualVocabularySaga(ManualVocabularyContentProxy content, ManualVocabularyLearningProxy learning,
                                SagaCompletableTable completableTable) {
        this.completableTable = completableTable;
        definition = step()
                .invokeParticipant(content.create, ManualVocabularyState::makeContentCommand)
                .onReply(CreateManualVocabularySuccess.class, ManualVocabularyState::contentSuccess)
                .onReply(CreateManualVocabularyFail.class, ManualVocabularyState::contentFailure)
                .withCompensation(content.rollback, ManualVocabularyState::rollbackContent)
                .step()
                .invokeParticipant(learning.create, ManualVocabularyState::makeLearningCommand)
                .onReply(CreateUserVocabularySuccess.class, ManualVocabularyState::learningSuccess)
                .onReply(CreateUserVocabularyFail.class, ManualVocabularyState::learningFailure)
                .withCompensation(learning.rollback, ManualVocabularyState::rollbackLearning)
                .build();
    }

    @Override public SagaDefinition<ManualVocabularyState> getSagaDefinition() { return definition; }

    @Override
    public void onSagaCompletedSuccessfully(String sagaId, ManualVocabularyState state) {
        complete(sagaId, ManualVocabularyResponse.builder().success(true).wordId(state.getWordId())
                .userVocabularyId(state.getUserVocabularyId()).message("Manual vocabulary added").build());
    }

    @Override
    public void onSagaRolledBack(String sagaId, ManualVocabularyState state) {
        completeExceptionally(sagaId, new IllegalStateException(
                state.getErrorMessage() == null ? "Manual vocabulary could not be added" : state.getErrorMessage()));
    }

    @SuppressWarnings("unchecked")
    private void complete(String sagaId, ManualVocabularyResponse response) {
        java.util.concurrent.CompletableFuture<ManualVocabularyResponse> future =
                (java.util.concurrent.CompletableFuture<ManualVocabularyResponse>) completableTable.get(ActionType.MANUAL_VOCABULARY, sagaId);
        if (future != null) future.complete(response);
    }

    private void completeExceptionally(String sagaId, RuntimeException exception) {
        java.util.concurrent.CompletableFuture<?> future = completableTable.get(ActionType.MANUAL_VOCABULARY, sagaId);
        if (future != null) future.completeExceptionally(exception);
    }
}
