package com.EnglishApp.orchestrator.domain.command.AI;

import io.eventuate.tram.commands.common.Command;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GenerateDictionaryMeaningCommand implements Command {
    private String source;
    private String word;
    private String partOfSpeech;
    private String dictionaryDefinition;
    private String meaningVi;
}
