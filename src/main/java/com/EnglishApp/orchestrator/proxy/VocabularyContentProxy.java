package com.EnglishApp.orchestrator.proxy;

import com.EnglishApp.orchestrator.domain.command.content.CreateVocabularyCommand;
import com.EnglishApp.orchestrator.domain.command.content.RollbackCreateVocabularyCommand;
import com.EnglishApp.orchestrator.domain.message.content.CreateVocabularyFail;
import com.EnglishApp.orchestrator.domain.message.content.CreateVocabularySuccess;
import com.EnglishApp.orchestrator.tramsaga.ServiceChannel;
import io.eventuate.tram.commands.common.Success;
import io.eventuate.tram.sagas.simpledsl.*;
import org.springframework.stereotype.Component;

@Component
public class VocabularyContentProxy {
    public final CommandEndpoint<CreateVocabularyCommand> create = CommandEndpointBuilder.forCommand(CreateVocabularyCommand.class).withChannel(ServiceChannel.CONTENT_CHANNEL).withReply(CreateVocabularySuccess.class).withReply(CreateVocabularyFail.class).build();
    public final CommandEndpoint<RollbackCreateVocabularyCommand> rollback = CommandEndpointBuilder.forCommand(RollbackCreateVocabularyCommand.class).withChannel(ServiceChannel.CONTENT_CHANNEL).withReply(Success.class).build();
}
