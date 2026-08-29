package com.EnglishApp.orchestrator.proxy;

import com.EnglishApp.orchestrator.domain.command.learning.AddUserVocabularyCommand;
import com.EnglishApp.orchestrator.domain.command.learning.RollbackAddUserVocabularyCommand;
import com.EnglishApp.orchestrator.domain.message.learning.AddUserVocabularyFail;
import com.EnglishApp.orchestrator.domain.message.learning.AddUserVocabularySuccess;
import com.EnglishApp.orchestrator.tramsaga.ServiceChannel;
import io.eventuate.tram.commands.common.Success;
import io.eventuate.tram.sagas.simpledsl.CommandEndpoint;
import io.eventuate.tram.sagas.simpledsl.CommandEndpointBuilder;
import org.springframework.stereotype.Component;

@Component
public class LearningServiceProxy {
    public final CommandEndpoint<AddUserVocabularyCommand> addUserVocabulary = CommandEndpointBuilder
            .forCommand(AddUserVocabularyCommand.class)
            .withChannel(ServiceChannel.LEARNING_CHANNEL)
            .withReply(AddUserVocabularySuccess.class)
            .withReply(AddUserVocabularyFail.class)
            .build();

    public final CommandEndpoint<RollbackAddUserVocabularyCommand> rollbackAddUserVocabulary = CommandEndpointBuilder
            .forCommand(RollbackAddUserVocabularyCommand.class)
            .withChannel(ServiceChannel.LEARNING_CHANNEL)
            .withReply(Success.class)
            .build();
}
