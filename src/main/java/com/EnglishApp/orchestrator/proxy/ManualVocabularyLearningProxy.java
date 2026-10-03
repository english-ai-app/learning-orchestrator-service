package com.EnglishApp.orchestrator.proxy;

import com.EnglishApp.orchestrator.domain.command.learning.CreateUserVocabularyCommand;
import com.EnglishApp.orchestrator.domain.command.learning.RollbackCreateUserVocabularyCommand;
import com.EnglishApp.orchestrator.domain.message.learning.CreateUserVocabularyFail;
import com.EnglishApp.orchestrator.domain.message.learning.CreateUserVocabularySuccess;
import com.EnglishApp.orchestrator.tramsaga.ServiceChannel;
import io.eventuate.tram.commands.common.Success;
import io.eventuate.tram.sagas.simpledsl.*;
import org.springframework.stereotype.Component;

@Component
public class ManualVocabularyLearningProxy {
    public final CommandEndpoint<CreateUserVocabularyCommand> create = CommandEndpointBuilder.forCommand(CreateUserVocabularyCommand.class).withChannel(ServiceChannel.LEARNING_CHANNEL).withReply(CreateUserVocabularySuccess.class).withReply(CreateUserVocabularyFail.class).build();
    public final CommandEndpoint<RollbackCreateUserVocabularyCommand> rollback = CommandEndpointBuilder.forCommand(RollbackCreateUserVocabularyCommand.class).withChannel(ServiceChannel.LEARNING_CHANNEL).withReply(Success.class).build();
}
