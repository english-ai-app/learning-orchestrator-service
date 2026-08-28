package com.EnglishApp.orchestrator.tramsaga;

import com.EnglishApp.orchestrator.proxy.AIServiceProxy;
import com.EnglishApp.orchestrator.tramsaga.state.ImageVocabularyState;
import io.eventuate.tram.sagas.orchestration.SagaDefinition;
import io.eventuate.tram.sagas.simpledsl.SimpleSaga;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class ImageVocabularySaga implements SimpleSaga<ImageVocabularyState> {
    private final SagaDefinition<ImageVocabularyState> sagaDefinition;

    public ImageVocabularySaga(final AIServiceProxy aiServiceProxy) {
        this.sagaDefinition =
                step()
                        .invokeParticipant(SagaChannels.AI_SERVICE, ImageVocabularyState::createDetectImageCommand)
                        .build();
    }

    @Override
    public SagaDefinition<ImageVocabularyState> getSagaDefinition() {
        return sagaDefinition;
    }
}
