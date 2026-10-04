package com.EnglishApp.orchestrator.tramsaga.state;

import com.EnglishApp.orchestrator.domain.command.content.CreateVocabularyCommand;
import com.EnglishApp.orchestrator.domain.command.content.RollbackCreateVocabularyCommand;
import com.EnglishApp.orchestrator.domain.command.learning.CreateUserVocabularyCommand;
import com.EnglishApp.orchestrator.domain.command.learning.RollbackCreateUserVocabularyCommand;
import com.EnglishApp.orchestrator.domain.dto.CreateVocabularyRequest;
import com.EnglishApp.orchestrator.domain.dto.ActionUserDTO;
import com.EnglishApp.orchestrator.domain.dto.VocabularyExampleInput;
import com.EnglishApp.orchestrator.domain.message.content.CreateVocabularyFail;
import com.EnglishApp.orchestrator.domain.message.content.CreateVocabularySuccess;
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
    private String ipa;
    private String partOfSpeech;
    private String audioUrl;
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
        ipa = request.getIpa();
        partOfSpeech = request.getPartOfSpeech();
        audioUrl = request.getAudioUrl();
        exampleSentences = request.getExampleSentences();
        source = request.getSource();
        actionUser = request.getActionUser();
        collectionId = request.getCollectionId();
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
        return CreateUserVocabularyCommand.builder().userId(userId).wordId(wordId).collectionId(collectionId).source(source).build();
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
