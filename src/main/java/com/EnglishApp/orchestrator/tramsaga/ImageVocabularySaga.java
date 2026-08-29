package com.EnglishApp.orchestrator.tramsaga;

import com.EnglishApp.orchestrator.domain.dto.ActionType;
import com.EnglishApp.orchestrator.domain.dto.DetectImageResponse;
import com.EnglishApp.orchestrator.domain.event.ImageVocabularyCompletedEvent;
import com.EnglishApp.orchestrator.domain.event.SagaRollbackEvent;
import com.EnglishApp.orchestrator.domain.message.AI.DetectImageFail;
import com.EnglishApp.orchestrator.domain.message.AI.DetectImageSuccess;
//import com.EnglishApp.orchestrator.domain.message.content.ResolveVocabularyFail;
//import com.EnglishApp.orchestrator.domain.message.content.ResolveVocabularySuccess;
//import com.EnglishApp.orchestrator.domain.message.learning.AddUserVocabularyFail;
//import com.EnglishApp.orchestrator.domain.message.learning.AddUserVocabularySuccess;
import com.EnglishApp.orchestrator.proxy.AIServiceProxy;
//import com.EnglishApp.orchestrator.proxy.ContentServiceProxy;
//import com.EnglishApp.orchestrator.proxy.LearningServiceProxy;
import com.EnglishApp.orchestrator.tramsaga.state.ImageVocabularyState;
import io.eventuate.tram.events.publisher.DomainEventPublisher;
import io.eventuate.tram.sagas.orchestration.SagaDefinition;
import io.eventuate.tram.sagas.simpledsl.SimpleSaga;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

import static com.EnglishApp.orchestrator.tramsaga.ServiceChannel.COMPLETE_SAGA_CHANNEL;
import static java.util.Collections.singletonList;

@Slf4j
@Component
public class ImageVocabularySaga implements SimpleSaga<ImageVocabularyState> {
    private final SagaDefinition<ImageVocabularyState> sagaDefinition;
    private final DomainEventPublisher domainEventPublisher;
    private final SagaCompletableTable sagaCompletableTable;

    public ImageVocabularySaga(final AIServiceProxy aiServiceProxy,
//                               final ContentServiceProxy contentServiceProxy,
//                               final LearningServiceProxy learningServiceProxy,
                               final DomainEventPublisher domainEventPublisher,
                               final SagaCompletableTable sagaCompletableTable) {
        this.sagaDefinition =
                step()
                        .invokeParticipant(aiServiceProxy.detectImage, ImageVocabularyState::makeDetectImageCommand)
                        .onReply(DetectImageSuccess.class, ImageVocabularyState::onReplyDetectImageSuccess)
                        .onReply(DetectImageFail.class, ImageVocabularyState::onReplyDetectImageFail)
//                        TODO: Enable these steps when the user chooses "Lưu từ vựng".
//                        .step()
//                        .invokeParticipant(contentServiceProxy.resolveVocabulary, ImageVocabularyState::makeResolveVocabularyCommand)
//                        .onReply(ResolveVocabularySuccess.class, ImageVocabularyState::onReplyResolveVocabularySuccess)
//                        .onReply(ResolveVocabularyFail.class, ImageVocabularyState::onReplyResolveVocabularyFail)
//                        .withCompensation(contentServiceProxy.rollbackResolveVocabulary, ImageVocabularyState::makeRollbackResolveVocabularyCommand)
//                        .step()
//                        .invokeParticipant(learningServiceProxy.addUserVocabulary, ImageVocabularyState::makeAddUserVocabularyCommand)
//                        .onReply(AddUserVocabularySuccess.class, ImageVocabularyState::onReplyAddUserVocabularySuccess)
//                        .onReply(AddUserVocabularyFail.class, ImageVocabularyState::onReplyAddUserVocabularyFail)
//                        .withCompensation(learningServiceProxy.rollbackAddUserVocabulary, ImageVocabularyState::makeRollbackAddUserVocabularyCommand)
                        .build();
        this.domainEventPublisher = domainEventPublisher;
        this.sagaCompletableTable = sagaCompletableTable;
    }

    @Override
    public SagaDefinition<ImageVocabularyState> getSagaDefinition() {
        return sagaDefinition;
    }

    @Override
    public void onSagaCompletedSuccessfully(String sagaId, ImageVocabularyState state) {
        log.info("image_vocabulary_saga_completed sagaId={} userId={} labelsCount={}",
                sagaId, state.getUserId(), state.getLabels() == null ? 0 : state.getLabels().size());
        ImageVocabularyCompletedEvent event = ImageVocabularyCompletedEvent.builder()
                .actionType(ActionType.IMAGE_VOCABULARY)
                .sagaId(sagaId)
                .message("ImageVocabularySaga completed successfully")
                .labels(state.getLabels())
                .vocabularies(state.getVocabularies())
                .addedWordIds(state.getAddedWordIds())
                .build();
        completeWaitingRequest(event);
        domainEventPublisher.publish(COMPLETE_SAGA_CHANNEL, sagaId, singletonList(event));
    }

    @Override
    public void onSagaRolledBack(String sagaId, ImageVocabularyState state) {
        log.warn("image_vocabulary_saga_rolled_back sagaId={} userId={} errorCode={} message={}",
                sagaId, state.getUserId(), state.getErrorCode(), state.getErrorMessage());
        SagaRollbackEvent event = SagaRollbackEvent.builder()
                .actionType(ActionType.IMAGE_VOCABULARY)
                .errorCode(state.getErrorCode())
                .message(state.getErrorMessage() == null ? "ImageVocabularySaga failed" : state.getErrorMessage())
                .build();
        failWaitingRequest(sagaId, event);
        domainEventPublisher.publish(COMPLETE_SAGA_CHANNEL, sagaId, singletonList(event));
    }

    @SuppressWarnings("unchecked")
    private void completeWaitingRequest(ImageVocabularyCompletedEvent event) {
        CompletableFuture<DetectImageResponse> completableFuture = (CompletableFuture<DetectImageResponse>)
                sagaCompletableTable.get(event.getActionType(), event.getSagaId());
        if (completableFuture == null) {
            log.info("saga_waiting_request_not_found sagaId={}", event.getSagaId());
            return;
        }

        completableFuture.complete(DetectImageResponse.builder()
                .success(true)
                .message(event.getMessage())
                .sagaId(event.getSagaId())
                .labels(event.getLabels())
                .vocabularies(event.getVocabularies())
                .addedWordIds(event.getAddedWordIds())
                .build());
        sagaCompletableTable.remove(event.getActionType(), event.getSagaId());
    }

    private void failWaitingRequest(String sagaId, SagaRollbackEvent event) {
        CompletableFuture<?> completableFuture = sagaCompletableTable.get(event.getActionType(), sagaId);
        if (completableFuture == null) {
            log.info("saga_waiting_request_not_found sagaId={}", sagaId);
            return;
        }

        String errorMessage = event.getMessage() == null ? "ImageVocabularySaga failed" : event.getMessage();
        completableFuture.completeExceptionally(new IllegalStateException(errorMessage));
        sagaCompletableTable.remove(event.getActionType(), sagaId);
    }
}
