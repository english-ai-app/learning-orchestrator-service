package com.EnglishApp.orchestrator.proxy;

import com.EnglishApp.orchestrator.domain.command.AI.DetectImageCommand;
import com.EnglishApp.orchestrator.domain.message.AI.DetectImageFail;
import com.EnglishApp.orchestrator.domain.message.AI.DetectImageSuccess;
import com.EnglishApp.orchestrator.tramsaga.ServiceChannel;
import io.eventuate.tram.sagas.simpledsl.CommandEndpoint;
import io.eventuate.tram.sagas.simpledsl.CommandEndpointBuilder;
import org.springframework.stereotype.Component;

@Component
public class AIServiceProxy {
    public final CommandEndpoint<DetectImageCommand> create = CommandEndpointBuilder
            .forCommand(DetectImageCommand.class)
            .withChannel(ServiceChannel.AI_CHANNEL)
            .withReply(DetectImageSuccess.class)
            .withReply(DetectImageFail.class)
//            .withReply(FailureMessage.class)
            .build();
}
