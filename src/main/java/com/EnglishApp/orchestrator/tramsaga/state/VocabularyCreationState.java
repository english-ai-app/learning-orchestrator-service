package com.EnglishApp.orchestrator.tramsaga.state;

import com.EnglishApp.orchestrator.common.DataUtil;
import com.EnglishApp.orchestrator.common.Const;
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
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@Slf4j
public class VocabularyCreationState {
    private Long userId;
    private String wordText;
    private String meaningVi;
    private String definition;
    private String dictionaryDefinition;
    private String ipa;
    private String partOfSpeech;
    private String wordForm;
    private String wordFormType;
    private String audioUrl;
    private String distractorWords;
    private String wordFormDistractorWords;
    private String synonyms;
    private String imageUrl;
    private List<VocabularyExampleInput> exampleSentences;
    private String source;
    private ActionUserDTO actionUser;
    private Long collectionId;
    private List<Long> collectionIds;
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
        if (Const.TRANSLATION_SOURCE.equalsIgnoreCase(DataUtil.trimToEmpty(source))) {
            source = Const.TRANSLATION_SOURCE;
            wordForm = request.getWordForm();
            wordFormType = request.getWordFormType();
        }
        actionUser = request.getActionUser();
        collectionId = request.getCollectionId();
        collectionIds = request.getCollectionIds();
    }

    public boolean requiresAiGeneration() {
        return !Const.TRANSLATION_SOURCE.equals(source);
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
        if (reply == null || DataUtil.isNullOrEmpty(reply.getMeaningVi())) {
            log.error("AI success reply is missing contextual meaning source={}", source);
            throw new IllegalStateException("AI service returned an empty contextual meaning");
        }
        wordForm = reply.getWordForm();
        if (DataUtil.hasText(reply.getIpa())) {
            ipa = reply.getIpa();
        }
        wordFormType = reply.getWordFormType();
        meaningVi = reply.getMeaningVi();
        if (DataUtil.hasText(reply.getDefinition())) {
            definition = reply.getDefinition();
        }
        if (DataUtil.hasText(reply.getPartOfSpeech())) {
            partOfSpeech = reply.getPartOfSpeech();
        }
        if (!DataUtil.isNullOrEmpty(reply.getExampleSentences())) {
            exampleSentences = reply.getExampleSentences();
        }
        distractorWords = reply.getDistractorWords();
        wordFormDistractorWords = reply.getWordFormDistractorWords();
        synonyms = reply.getSynonyms();
        log.info("AI success reply accepted source={} hasDefinition={} exampleCount={}",
                source, DataUtil.hasText(definition),
                exampleSentences == null ? 0 : exampleSentences.size());
    }

    public void onDictionaryMeaningGenerationFailed(GenerateDictionaryMeaningFail reply) {
        if (reply == null) {
            errorCode = "AI_DICTIONARY_MEANING_FAILED";
            errorMessage = "AI service returned an empty failure reply";
        } else {
            errorCode = DataUtil.emptyToDefault(reply.getErrorCode(), "AI_DICTIONARY_MEANING_FAILED");
            errorMessage = DataUtil.emptyToDefault(reply.getMessage(), "AI service could not generate vocabulary meaning");
        }
        log.error("AI participant failed source={} errorCode={} errorMessage={}", source, errorCode, errorMessage);
        throw new IllegalStateException(errorMessage);
    }

    public CreateVocabularyCommand makeContentCommand() {
        log.info("Dispatching create-vocabulary command source={} exampleCount={}",
                source, exampleSentences == null ? 0 : exampleSentences.size());
        return CreateVocabularyCommand.builder()
                .wordText(wordText)
                .meaningVi(meaningVi)
                .definition(definition)
                .ipa(ipa)
                .partOfSpeech(partOfSpeech)
                .wordForm(wordForm)
                .wordFormType(wordFormType)
                .audioUrl(audioUrl)
                .distractorWords(distractorWords)
                .wordFormDistractorWords(wordFormDistractorWords)
                .synonyms(synonyms)
                .exampleSentences(exampleSentences)
                .source(source)
                .actionUser(actionUser)
                .build();
    }

    public RollbackCreateVocabularyCommand rollbackContent() {
        return RollbackCreateVocabularyCommand.builder().wordId(wordId).build();
    }

    public CreateUserVocabularyCommand makeLearningCommand() {
        log.info("Dispatching create-user-vocabulary command source={} userId={} wordId={} collectionId={}",
                source, userId, wordId, collectionId);
        return CreateUserVocabularyCommand.builder().userId(userId).wordId(wordId).collectionId(collectionId)
                .collectionIds(collectionIds).source(source).imageUrl(imageUrl).build();
    }

    public RollbackCreateUserVocabularyCommand rollbackLearning() {
        return RollbackCreateUserVocabularyCommand.builder().userVocabularyId(userVocabularyId).build();
    }

    public void contentSuccess(CreateVocabularySuccess reply) {
        if (reply == null || reply.getWordId() == null) {
            errorCode = "CONTENT_CREATE_VOCABULARY_INVALID_REPLY";
            errorMessage = "Content service returned success without a word ID";
            log.error("Content success reply is invalid source={}", source);
            throw new IllegalStateException(errorMessage);
        }
        wordId = reply.getWordId();
        log.info("Content participant succeeded source={} wordId={}", source, wordId);
    }

    public void contentFailure(CreateVocabularyFail reply) {
        if (reply == null) {
            errorCode = "CONTENT_CREATE_VOCABULARY_FAILED";
            errorMessage = "Content service returned an empty failure reply";
        } else {
            errorCode = DataUtil.emptyToDefault(reply.getErrorCode(), "CONTENT_CREATE_VOCABULARY_FAILED");
            errorMessage = DataUtil.emptyToDefault(reply.getMessage(), "Content service could not create vocabulary");
        }
        log.error("Content participant failed source={} errorCode={} errorMessage={}",
                source, errorCode, errorMessage);
        throw new IllegalStateException(errorMessage);
    }

    public void learningSuccess(CreateUserVocabularySuccess reply) {
        if (reply == null || reply.getUserVocabularyId() == null) {
            errorCode = "LEARNING_CREATE_USER_VOCABULARY_INVALID_REPLY";
            errorMessage = "Learning service returned success without a user vocabulary ID";
            log.error("Learning success reply is invalid source={} wordId={}", source, wordId);
            throw new IllegalStateException(errorMessage);
        }
        userVocabularyId = reply.getUserVocabularyId();
        log.info("Learning participant succeeded source={} wordId={} userVocabularyId={}",
                source, wordId, userVocabularyId);
    }

    public void learningFailure(CreateUserVocabularyFail reply) {
        if (reply == null) {
            errorCode = "LEARNING_CREATE_USER_VOCABULARY_FAILED";
            errorMessage = "Learning service returned an empty failure reply";
        } else {
            errorCode = DataUtil.emptyToDefault(reply.getErrorCode(), "LEARNING_CREATE_USER_VOCABULARY_FAILED");
            errorMessage = DataUtil.emptyToDefault(reply.getMessage(), "Learning service could not save user vocabulary");
        }
        log.error("Learning participant failed source={} wordId={} errorCode={} errorMessage={}",
                source, wordId, errorCode, errorMessage);
        throw new IllegalStateException(errorMessage);
    }
}
