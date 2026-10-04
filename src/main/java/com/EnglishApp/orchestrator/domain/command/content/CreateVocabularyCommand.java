package com.EnglishApp.orchestrator.domain.command.content;

import io.eventuate.tram.commands.common.Command;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CreateVocabularyCommand implements Command {
    private String wordText;
    private String meaningVi;
    private String definition;
    private String ipa;
    private String partOfSpeech;
    private String exampleSentence;
    private String exampleTranslation;
    private String exampleSentence2;
    private String exampleTranslation2;
    private String type;
}
