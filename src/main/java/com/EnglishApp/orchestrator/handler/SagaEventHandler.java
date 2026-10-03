package com.EnglishApp.orchestrator.handler;

import com.EnglishApp.orchestrator.domain.dto.ActionType;
import com.EnglishApp.orchestrator.domain.dto.DetectImageResponse;
import com.EnglishApp.orchestrator.domain.event.ImageVocabularyCompletedEvent;
import com.EnglishApp.orchestrator.domain.event.SagaRollbackEvent;
import com.EnglishApp.orchestrator.tramsaga.SagaCompletableTable;
import io.eventuate.tram.events.subscriber.DomainEventEnvelope;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

import static java.util.Objects.isNull;

@Slf4j
@Component
@RequiredArgsConstructor
public class SagaEventHandler {
    public static final String SAGA_PROCESSING_MESSAGE = "This Saga instance does not process sagaId=";
    private final SagaCompletableTable sagaCompletableTable;

    @SuppressWarnings("unchecked")
    public void completeImageVocabulary(ImageVocabularyCompletedEvent event) {
        CompletableFuture<DetectImageResponse> completableFuture = (CompletableFuture<DetectImageResponse>) sagaCompletableTable.get(event.getActionType(), event.getSagaId());
        if (isNull(completableFuture)) {
            log.info(SAGA_PROCESSING_MESSAGE + event.getSagaId());
            return;
        }

        log.info("saga_complete_event_received sagaId={} labelsCount={} tableSize={}",
                event.getSagaId(), event.getLabels() == null ? 0 : event.getLabels().size(), sagaCompletableTable.size());
        completableFuture.complete(DetectImageResponse.builder()
                .success(true)
                .message(event.getMessage())
                .sagaId(event.getSagaId())
                .collectionId(event.getCollectionId())
                .source(event.getSource())
                .tempImageKey(event.getTempImageKey())
                .labels(event.getLabels())
                .items(event.getItems())
                .build());
        sagaCompletableTable.remove(event.getActionType(), event.getSagaId());
    }

    public void rollbackImageVocabulary(DomainEventEnvelope<SagaRollbackEvent> dee) {
        SagaRollbackEvent event = dee.getEvent();
        CompletableFuture<?> completableFuture = sagaCompletableTable.get(event.getActionType(), dee.getAggregateId());
        if (isNull(completableFuture)) {
            log.info(SAGA_PROCESSING_MESSAGE + dee.getAggregateId());
            return;
        }

        String errorMessage = event.getMessage() == null ? "ImageVocabularySaga failed" : event.getMessage();
        log.warn("saga_rollback_event_received sagaId={} errorCode={} message={}",
                dee.getAggregateId(), event.getErrorCode(), errorMessage);
        completableFuture.completeExceptionally(new IllegalStateException(errorMessage));
        sagaCompletableTable.remove(ActionType.IMAGE_VOCABULARY, dee.getAggregateId());
    }
}
