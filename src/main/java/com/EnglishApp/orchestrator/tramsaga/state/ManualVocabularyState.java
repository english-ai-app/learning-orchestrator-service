package com.EnglishApp.orchestrator.tramsaga.state;

import com.EnglishApp.orchestrator.domain.command.content.CreateManualVocabularyCommand;
import com.EnglishApp.orchestrator.domain.command.content.RollbackCreateManualVocabularyCommand;
import com.EnglishApp.orchestrator.domain.command.learning.CreateUserVocabularyCommand;
import com.EnglishApp.orchestrator.domain.command.learning.RollbackCreateUserVocabularyCommand;
import com.EnglishApp.orchestrator.domain.dto.ManualVocabularyDTO;
import com.EnglishApp.orchestrator.domain.message.content.CreateManualVocabularyFail;
import com.EnglishApp.orchestrator.domain.message.content.CreateManualVocabularySuccess;
import com.EnglishApp.orchestrator.domain.message.learning.CreateUserVocabularyFail;
import com.EnglishApp.orchestrator.domain.message.learning.CreateUserVocabularySuccess;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ManualVocabularyState {
    private Long userId;
    private String wordText;
    private String meaningVi;
    private String exampleSentence;
    private String exampleTranslation;
    private String source;
    private Long collectionId;
    private Long wordId;
    private Long userVocabularyId;
    private String errorCode;
    private String errorMessage;

    public ManualVocabularyState(ManualVocabularyDTO request) {
        userId = request.getUserId();
        wordText = request.getWordText();
        meaningVi = request.getMeaningVi();
        exampleSentence = request.getExampleSentence();
        exampleTranslation = request.getExampleTranslation();
        source = request.getSource() == null ? "MANUAL" : request.getSource();
        collectionId = request.getCollectionId();
    }

    public CreateManualVocabularyCommand makeContentCommand() {
        return CreateManualVocabularyCommand.builder()
                .wordText(wordText)
                .meaningVi(meaningVi)
                .exampleSentence(exampleSentence)
                .exampleTranslation(exampleTranslation)
                .build();
    }

    public RollbackCreateManualVocabularyCommand rollbackContent() {
        return RollbackCreateManualVocabularyCommand.builder().wordId(wordId).build();
    }

    public CreateUserVocabularyCommand makeLearningCommand() {
        return CreateUserVocabularyCommand.builder().userId(userId).wordId(wordId).collectionId(collectionId).source(source).build();
    }

    public RollbackCreateUserVocabularyCommand rollbackLearning() {
        return RollbackCreateUserVocabularyCommand.builder().userVocabularyId(userVocabularyId).build();
    }

    public void contentSuccess(CreateManualVocabularySuccess reply) {
        wordId = reply.getWordId();
    }

    public void contentFailure(CreateManualVocabularyFail reply) {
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
