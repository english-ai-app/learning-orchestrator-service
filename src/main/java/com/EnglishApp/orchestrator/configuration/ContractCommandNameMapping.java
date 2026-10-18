package com.EnglishApp.orchestrator.configuration;

import com.EnglishApp.orchestrator.domain.command.AI.DetectImageCommand;
import com.EnglishApp.orchestrator.domain.command.AI.GenerateDictionaryMeaningCommand;
import com.EnglishApp.orchestrator.domain.command.content.CreateVocabularyCommand;
import com.EnglishApp.orchestrator.domain.command.content.ResolveVocabularyCommand;
import com.EnglishApp.orchestrator.domain.command.content.RollbackCreateVocabularyCommand;
import com.EnglishApp.orchestrator.domain.command.content.RollbackResolveVocabularyCommand;
import com.EnglishApp.orchestrator.domain.command.learning.AddUserVocabularyCommand;
import com.EnglishApp.orchestrator.domain.command.learning.CreateUserVocabularyCommand;
import com.EnglishApp.orchestrator.domain.command.learning.RollbackAddUserVocabularyCommand;
import com.EnglishApp.orchestrator.domain.command.learning.RollbackCreateUserVocabularyCommand;
import io.eventuate.tram.commands.common.Command;
import io.eventuate.tram.commands.common.CommandNameMapping;

import java.util.Map;

public class ContractCommandNameMapping implements CommandNameMapping {
    private final Map<String, String> commandClasses = Map.of(
            DetectImageCommand.class.getSimpleName(), DetectImageCommand.class.getName(),
            GenerateDictionaryMeaningCommand.class.getSimpleName(), GenerateDictionaryMeaningCommand.class.getName(),
            CreateVocabularyCommand.class.getSimpleName(), CreateVocabularyCommand.class.getName(),
            RollbackCreateVocabularyCommand.class.getSimpleName(), RollbackCreateVocabularyCommand.class.getName(),
            ResolveVocabularyCommand.class.getSimpleName(), ResolveVocabularyCommand.class.getName(),
            RollbackResolveVocabularyCommand.class.getSimpleName(), RollbackResolveVocabularyCommand.class.getName(),
            CreateUserVocabularyCommand.class.getSimpleName(), CreateUserVocabularyCommand.class.getName(),
            RollbackCreateUserVocabularyCommand.class.getSimpleName(), RollbackCreateUserVocabularyCommand.class.getName(),
            AddUserVocabularyCommand.class.getSimpleName(), AddUserVocabularyCommand.class.getName(),
            RollbackAddUserVocabularyCommand.class.getSimpleName(), RollbackAddUserVocabularyCommand.class.getName()
    );

    @Override
    public String commandToExternalCommandType(Command command) {
        return command.getClass().getSimpleName();
    }

    @Override
    public String externalCommandTypeToCommandClassName(String commandType) {
        return commandClasses.getOrDefault(commandType, commandType);
    }
}
