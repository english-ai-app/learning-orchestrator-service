package com.EnglishApp.orchestrator.proxy;

import com.EnglishApp.orchestrator.domain.command.content.CreateManualVocabularyCommand;
import com.EnglishApp.orchestrator.domain.command.content.RollbackCreateManualVocabularyCommand;
import com.EnglishApp.orchestrator.domain.message.content.CreateManualVocabularyFail;
import com.EnglishApp.orchestrator.domain.message.content.CreateManualVocabularySuccess;
import com.EnglishApp.orchestrator.tramsaga.ServiceChannel;
import io.eventuate.tram.commands.common.Success;
import io.eventuate.tram.sagas.simpledsl.*;
import org.springframework.stereotype.Component;

@Component
public class ManualVocabularyContentProxy {
    public final CommandEndpoint<CreateManualVocabularyCommand> create = CommandEndpointBuilder.forCommand(CreateManualVocabularyCommand.class).withChannel(ServiceChannel.CONTENT_CHANNEL).withReply(CreateManualVocabularySuccess.class).withReply(CreateManualVocabularyFail.class).build();
    public final CommandEndpoint<RollbackCreateManualVocabularyCommand> rollback = CommandEndpointBuilder.forCommand(RollbackCreateManualVocabularyCommand.class).withChannel(ServiceChannel.CONTENT_CHANNEL).withReply(Success.class).build();
}
