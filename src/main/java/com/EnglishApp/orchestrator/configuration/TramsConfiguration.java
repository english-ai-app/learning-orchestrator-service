package com.EnglishApp.orchestrator.configuration;

import com.EnglishApp.orchestrator.tramsaga.ImageVocabularySaga;
import com.EnglishApp.orchestrator.tramsaga.VocabularyCreationSaga;
import com.EnglishApp.orchestrator.tramsaga.state.ImageVocabularyState;
import com.EnglishApp.orchestrator.tramsaga.state.VocabularyCreationState;
import io.eventuate.tram.commands.common.CommandNameMapping;
import io.eventuate.tram.consumer.common.DuplicateMessageDetector;
import io.eventuate.tram.consumer.common.NoopDuplicateMessageDetector;
import io.eventuate.tram.events.common.DomainEventNameMapping;
import io.eventuate.tram.events.subscriber.DomainEventDispatcher;
import io.eventuate.tram.events.subscriber.DomainEventHandlers;
import io.eventuate.tram.commands.producer.CommandProducer;
import io.eventuate.tram.messaging.consumer.MessageConsumer;
import io.eventuate.tram.sagas.common.SagaLockManager;
import io.eventuate.tram.sagas.orchestration.SagaCommandProducer;
import io.eventuate.tram.sagas.orchestration.SagaInstanceRepository;
import io.eventuate.tram.sagas.orchestration.SagaManager;
import io.eventuate.tram.sagas.orchestration.SagaManagerImpl;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.UUID;

@Configuration
public class TramsConfiguration {

    @Bean
    public DuplicateMessageDetector duplicateMessageDetector() {
        return new NoopDuplicateMessageDetector();
    }

    @Bean
    @Primary
    public CommandNameMapping commandNameMapping() {
        return new ContractCommandNameMapping();
    }

    @Bean
    public DomainEventDispatcher completeEventDispatcher(DomainEventHandlers domainEventHandlers, MessageConsumer messageConsumer, DomainEventNameMapping domainEventNameMapping) {
        return new DomainEventDispatcher("learningSagaEvents-" + UUID.randomUUID(), domainEventHandlers, messageConsumer, domainEventNameMapping);
    }

    @Bean(initMethod = "subscribeToReplyChannel")
    public SagaManager<ImageVocabularyState> imageVocabularySagaManager(ImageVocabularySaga saga,
                                                                        SagaInstanceRepository sagaInstanceRepository,
                                                                        CommandProducer commandProducer,
                                                                        MessageConsumer messageConsumer,
                                                                        SagaLockManager sagaLockManager,
                                                                        SagaCommandProducer sagaCommandProducer) {
        return new SagaManagerImpl<>(
                saga,
                sagaInstanceRepository,
                commandProducer,
                messageConsumer,
                sagaLockManager,
                sagaCommandProducer
        );
    }

    @Bean(initMethod = "subscribeToReplyChannel")
    public SagaManager<VocabularyCreationState> vocabularyCreationSagaManager(VocabularyCreationSaga saga,
                                                                              SagaInstanceRepository sagaInstanceRepository,
                                                                              CommandProducer commandProducer,
                                                                              MessageConsumer messageConsumer,
                                                                              SagaLockManager sagaLockManager,
                                                                              SagaCommandProducer sagaCommandProducer) {
        return new SagaManagerImpl<>(
                saga,
                sagaInstanceRepository,
                commandProducer,
                messageConsumer,
                sagaLockManager,
                sagaCommandProducer
        );
    }
}
