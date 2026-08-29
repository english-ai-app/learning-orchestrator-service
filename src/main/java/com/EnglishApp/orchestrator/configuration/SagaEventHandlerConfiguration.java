package com.EnglishApp.orchestrator.configuration;

import com.EnglishApp.orchestrator.domain.event.ImageVocabularyCompletedEvent;
import com.EnglishApp.orchestrator.domain.event.SagaRollbackEvent;
import com.EnglishApp.orchestrator.handler.SagaEventHandler;
import com.EnglishApp.orchestrator.tramsaga.ServiceChannel;
import io.eventuate.tram.events.subscriber.DomainEventHandlers;
import io.eventuate.tram.events.subscriber.DomainEventHandlersBuilder;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class SagaEventHandlerConfiguration {
    private final SagaEventHandler sagaEventHandler;

    @Bean
    public DomainEventHandlers domainEventHandlers() {
        return DomainEventHandlersBuilder
                .forAggregateType(ServiceChannel.COMPLETE_SAGA_CHANNEL)
                .onEvent(ImageVocabularyCompletedEvent.class, dee -> sagaEventHandler.completeImageVocabulary(dee.getEvent()))
                .onEvent(SagaRollbackEvent.class, sagaEventHandler::rollbackImageVocabulary)
                .build();
    }
}
