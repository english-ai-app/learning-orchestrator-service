package com.EnglishApp.orchestrator.tramsaga.state;

import com.EnglishApp.orchestrator.domain.command.content.CreateVocabularyCommand;
import com.EnglishApp.orchestrator.domain.command.content.RollbackCreateVocabularyCommand;
import com.EnglishApp.orchestrator.domain.command.AI.GenerateDictionaryMeaningCommand;
import com.EnglishApp.orchestrator.domain.command.learning.CreateUserVocabularyCommand;
import com.EnglishApp.orchestrator.domain.command.learning.RollbackCreateUserVocabularyCommand;
import com.EnglishApp.orchestrator.domain.dto.CreateVocabularyRequest;
import com.EnglishApp.orchestrator.domain.dto.ActionUserDTO;
import com.EnglishApp.orchestrator.domain.dto.VocabularyExampleInput;
import com.EnglishApp.orchestrator.domain.message.content.CreateVocabularyFail;
import com.EnglishApp.orchestrator.domain.message.content.CreateVocabularySuccess;
import com.EnglishApp.orchestrator.domain.message.AI.GenerateDictionaryMeaningFail;
import com.EnglishApp.orchestrator.domain.message.AI.GenerateDictionaryMeaningSuccess;
import com.EnglishApp.orchestrator.domain.message.learning.CreateUserVocabularyFail;
import com.EnglishApp.orchestrator.domain.message.learning.CreateUserVocabularySuccess;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class VocabularyCreationState {
    private Long userId;
    private String wordText;
    private String meaningVi;
    private String definition;
    private String dictionaryDefinition;
    private String ipa;
    private String partOfSpeech;
    private String audioUrl;
    private String imageUrl;
    private List<VocabularyExampleInput> exampleSentences;
    private String source;
    private ActionUserDTO actionUser;
    private Long collectionId;
    private Long wordId;
    private Long userVocabularyId;
    private String errorCode;
    private String errorMessage;

    public VocabularyCreationState(CreateVocabularyRequest request) {
        userId = request.getUserId();
        wordText = request.getWordText();
        meaningVi = request.getMeaningVi();
        definition = request.getDefinition();
        dictionaryDefinition = request.getDictionaryDefinition();
        ipa = request.getIpa();
        partOfSpeech = request.getPartOfSpeech();
        audioUrl = request.getAudioUrl();
        imageUrl = request.getImageUrl();
        exampleSentences = request.getExampleSentences();
        source = request.getSource();
        actionUser = request.getActionUser();
        collectionId = request.getCollectionId();
    }

    public GenerateDictionaryMeaningCommand makeGenerateDictionaryMeaningCommand() {
        return GenerateDictionaryMeaningCommand.builder()
                .source(source)
                .word(wordText)
                .partOfSpeech(partOfSpeech)
                .dictionaryDefinition(dictionaryDefinition)
                .meaningVi(meaningVi)
                .definition(definition)
                .exampleSentences(exampleSentences)
                .build();
    }

    public void onDictionaryMeaningGenerated(GenerateDictionaryMeaningSuccess reply) {
        if (reply == null || reply.getMeaningVi() == null || reply.getMeaningVi().isBlank()) {
            throw new IllegalStateException("AI service returned an empty contextual meaning");
        }
        meaningVi = reply.getMeaningVi();
        if (reply.getDefinition() != null && !reply.getDefinition().isBlank()) {
            definition = reply.getDefinition();
        }
        if (reply.getPartOfSpeech() != null && !reply.getPartOfSpeech().isBlank()) {
            partOfSpeech = reply.getPartOfSpeech();
        }
        if (reply.getExampleSentences() != null && !reply.getExampleSentences().isEmpty()) {
            exampleSentences = reply.getExampleSentences();
        }
    }

    public void onDictionaryMeaningGenerationFailed(GenerateDictionaryMeaningFail reply) {
        errorCode = reply.getErrorCode();
        errorMessage = reply.getMessage();
        throw new IllegalStateException(errorMessage);
    }

    public CreateVocabularyCommand makeContentCommand() {
        return CreateVocabularyCommand.builder()
                .wordText(wordText)
                .meaningVi(meaningVi)
                .definition(definition)
                .ipa(ipa)
                .partOfSpeech(partOfSpeech)
                .audioUrl(audioUrl)
                .exampleSentences(exampleSentences)
                .source(source)
                .actionUser(actionUser)
                .build();
    }

    public RollbackCreateVocabularyCommand rollbackContent() {
        return RollbackCreateVocabularyCommand.builder().wordId(wordId).build();
    }

    public CreateUserVocabularyCommand makeLearningCommand() {
        return CreateUserVocabularyCommand.builder().userId(userId).wordId(wordId).collectionId(collectionId)
                .source(source).imageUrl(imageUrl).build();
    }

    public RollbackCreateUserVocabularyCommand rollbackLearning() {
        return RollbackCreateUserVocabularyCommand.builder().userVocabularyId(userVocabularyId).build();
    }

    public void contentSuccess(CreateVocabularySuccess reply) {
        wordId = reply.getWordId();
    }

    public void contentFailure(CreateVocabularyFail reply) {
        errorCode = reply.getErrorCode();
        errorMessage = reply.getMessage();
        throw new IllegalStateException(errorMessage);
    }

    public void learningSuccess(CreateUserVocabularySuccess reply) {
        userVocabularyId = reply.getUserVocabularyId();
    }

    public void learningFailure(CreateUserVocabularyFail reply) {
        errorCode = reply.getErrorCode();
        errorMessage = reply.getMessage();
        throw new IllegalStateException(errorMessage);
    }
}
