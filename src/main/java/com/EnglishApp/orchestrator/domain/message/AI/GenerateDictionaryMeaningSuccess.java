package com.EnglishApp.orchestrator.domain.message.AI;

import com.EnglishApp.orchestrator.domain.dto.VocabularyExampleInput;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GenerateDictionaryMeaningSuccess implements Serializable {
    private String meaningVi;
    private String ipa;
    private String definition;
    private String partOfSpeech;
    private String wordForm;
    private String wordFormType;
    private List<VocabularyExampleInput> exampleSentences;
    private String distractorWords;
    private String wordFormDistractorWords;
    private String synonyms;
}
