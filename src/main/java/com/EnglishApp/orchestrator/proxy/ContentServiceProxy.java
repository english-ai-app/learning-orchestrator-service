package com.EnglishApp.orchestrator.proxy;

import com.EnglishApp.orchestrator.domain.command.content.ResolveVocabularyCommand;
import com.EnglishApp.orchestrator.domain.command.content.RollbackResolveVocabularyCommand;
import com.EnglishApp.orchestrator.domain.message.content.ResolveVocabularyFail;
import com.EnglishApp.orchestrator.domain.message.content.ResolveVocabularySuccess;
import com.EnglishApp.orchestrator.tramsaga.ServiceChannel;
import io.eventuate.tram.commands.common.Success;
import io.eventuate.tram.sagas.simpledsl.CommandEndpoint;
import io.eventuate.tram.sagas.simpledsl.CommandEndpointBuilder;
import org.springframework.stereotype.Component;

@Component
public class ContentServiceProxy {
    public final CommandEndpoint<ResolveVocabularyCommand> resolveVocabulary = CommandEndpointBuilder
            .forCommand(ResolveVocabularyCommand.class)
            .withChannel(ServiceChannel.CONTENT_CHANNEL)
            .withReply(ResolveVocabularySuccess.class)
            .withReply(ResolveVocabularyFail.class)
            .build();

    public final CommandEndpoint<RollbackResolveVocabularyCommand> rollbackResolveVocabulary = CommandEndpointBuilder
            .forCommand(RollbackResolveVocabularyCommand.class)
            .withChannel(ServiceChannel.CONTENT_CHANNEL)
            .withReply(Success.class)
            .build();
}
