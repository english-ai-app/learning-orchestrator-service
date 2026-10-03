package com.EnglishApp.orchestrator.service.Impl;

import com.EnglishApp.orchestrator.domain.dto.DetectImageResponse;
import com.EnglishApp.orchestrator.domain.dto.ImageVocabularyDTO;
import com.EnglishApp.orchestrator.domain.dto.ActionType;
import com.EnglishApp.orchestrator.service.DetectImageService;
import com.EnglishApp.orchestrator.tramsaga.SagaCompletableTable;
import com.EnglishApp.orchestrator.tramsaga.ImageVocabularySaga;
import com.EnglishApp.orchestrator.tramsaga.state.ImageVocabularyState;
import io.eventuate.tram.sagas.orchestration.SagaInstance;
import io.eventuate.tram.sagas.orchestration.SagaInstanceFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class DetectImageServiceImpl implements DetectImageService {
    private final ImageVocabularySaga imageVocabularySaga;
    private final SagaInstanceFactory sagaInstanceFactory;
    private final SagaCompletableTable sagaCompletableTable;

    @Override
    public CompletableFuture<DetectImageResponse> detectImage(ImageVocabularyDTO request) {
        CompletableFuture<DetectImageResponse> completableFuture = new CompletableFuture<>();
        try {
            ImageVocabularyState sagaData = new ImageVocabularyState(request);
            SagaInstance sagaInstance = sagaInstanceFactory.create(imageVocabularySaga, sagaData);
            sagaCompletableTable.put(ActionType.IMAGE_VOCABULARY, sagaInstance.getId(), completableFuture);
            log.info("saga_started action={} sagaId={} userId={}",
                    ActionType.IMAGE_VOCABULARY, sagaInstance.getId(), request.getUserId());
        } catch (IllegalArgumentException | NullPointerException e) {
            log.error(e.getMessage(), e);
            completableFuture.completeExceptionally(new IllegalArgumentException(e.getMessage(), e));
        } catch (RuntimeException e) {
            log.error(e.getMessage(), e);
            completableFuture.completeExceptionally(e);
        }
        return completableFuture;
    }
}
