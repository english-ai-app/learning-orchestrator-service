package com.EnglishApp.orchestrator.proxy;

import com.EnglishApp.orchestrator.domain.command.AI.DetectImageCommand;
import com.EnglishApp.orchestrator.domain.command.AI.GenerateDictionaryMeaningCommand;
import com.EnglishApp.orchestrator.domain.message.AI.DetectImageFail;
import com.EnglishApp.orchestrator.domain.message.AI.DetectImageSuccess;
import com.EnglishApp.orchestrator.domain.message.AI.GenerateDictionaryMeaningFail;
import com.EnglishApp.orchestrator.domain.message.AI.GenerateDictionaryMeaningSuccess;
import com.EnglishApp.orchestrator.tramsaga.ServiceChannel;
import io.eventuate.tram.sagas.simpledsl.CommandEndpoint;
import io.eventuate.tram.sagas.simpledsl.CommandEndpointBuilder;
import org.springframework.stereotype.Component;

@Component
public class AIServiceProxy {
    public final CommandEndpoint<DetectImageCommand> detectImage = CommandEndpointBuilder
            .forCommand(DetectImageCommand.class)
            .withChannel(ServiceChannel.AI_CHANNEL)
            .withReply(DetectImageSuccess.class)
            .withReply(DetectImageFail.class)
            .build();

    public final CommandEndpoint<GenerateDictionaryMeaningCommand> generateDictionaryMeaning = CommandEndpointBuilder
            .forCommand(GenerateDictionaryMeaningCommand.class)
            .withChannel(ServiceChannel.AI_CHANNEL)
            .withReply(GenerateDictionaryMeaningSuccess.class)
            .withReply(GenerateDictionaryMeaningFail.class)
            .build();
}
