package com.EnglishApp.orchestrator.domain.command.content;

import com.EnglishApp.orchestrator.domain.dto.VocabularyExampleInput;
import com.EnglishApp.orchestrator.domain.dto.ActionUserDTO;
import io.eventuate.tram.commands.common.Command;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CreateVocabularyCommand implements Command {
    private String wordText;
    private String meaningVi;
    private String definition;
    private String ipa;
    private String partOfSpeech;
    private String wordForm;
    private String wordFormType;
    private String audioUrl;
    private String distractorWords;
    private String wordFormDistractorWords;
    private String synonyms;
    private List<VocabularyExampleInput> exampleSentences;
    private String source;
    private ActionUserDTO actionUser;
}
