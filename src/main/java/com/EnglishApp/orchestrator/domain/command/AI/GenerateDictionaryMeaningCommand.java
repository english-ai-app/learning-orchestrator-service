package com.EnglishApp.orchestrator.domain.command.AI;

import com.EnglishApp.orchestrator.domain.dto.VocabularyExampleInput;
import io.eventuate.tram.commands.common.Command;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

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
    private String definition;
    private List<VocabularyExampleInput> exampleSentences;
}
