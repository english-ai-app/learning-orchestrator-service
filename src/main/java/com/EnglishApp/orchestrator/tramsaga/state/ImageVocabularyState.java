package com.EnglishApp.orchestrator.tramsaga.state;

import com.EnglishApp.orchestrator.common.DataUtil;
import com.EnglishApp.orchestrator.domain.command.AI.DetectImageCommand;
import com.EnglishApp.orchestrator.domain.command.content.ResolveVocabularyCommand;
import com.EnglishApp.orchestrator.domain.command.content.RollbackResolveVocabularyCommand;
import com.EnglishApp.orchestrator.domain.command.learning.AddUserVocabularyCommand;
import com.EnglishApp.orchestrator.domain.command.learning.RollbackAddUserVocabularyCommand;
import com.EnglishApp.orchestrator.domain.dto.DetectedLabelDTO;
import com.EnglishApp.orchestrator.domain.dto.ImageVocabularyDTO;
import com.EnglishApp.orchestrator.domain.dto.VocabularyDTO;
import com.EnglishApp.orchestrator.domain.message.AI.DetectImageFail;
import com.EnglishApp.orchestrator.domain.message.AI.DetectImageSuccess;
import com.EnglishApp.orchestrator.domain.message.content.ResolveVocabularyFail;
import com.EnglishApp.orchestrator.domain.message.content.ResolveVocabularySuccess;
import com.EnglishApp.orchestrator.domain.message.learning.AddUserVocabularyFail;
import com.EnglishApp.orchestrator.domain.message.learning.AddUserVocabularySuccess;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Getter
@Setter
@NoArgsConstructor
public class ImageVocabularyState {
    private static final String SOURCE_DETECTION = "DETECTION";

    private Long userId;
    private String imageUrl;
    private String imageBase64;
    private String imageContentType;
    private String imageFileName;
    private Long collectionId;
    private String tempImageKey;
    private List<DetectedLabelDTO> labels = new ArrayList<>();
    private List<VocabularyDTO> vocabularies = new ArrayList<>();
    private List<Long> addedWordIds = new ArrayList<>();
    private String errorCode;
    private String errorMessage;

    public ImageVocabularyState(ImageVocabularyDTO request) {
        this.userId = request.getUserId();
        this.imageUrl = request.getImageUrl();
        this.imageBase64 = request.getImageBase64();
        this.imageContentType = request.getImageContentType();
        this.imageFileName = request.getImageFileName();
        this.collectionId = request.getCollectionId();
        this.tempImageKey = request.getTempImageKey();
    }

    public DetectImageCommand makeDetectImageCommand() {
        log.info("saga_detect_image_command userId={} source={} fileName={} contentType={} base64Bytes={}",
                userId,
                DataUtil.isNullOrEmpty(imageUrl) ? "base64" : "url",
                imageFileName,
                imageContentType,
                imageBase64 == null ? 0 : imageBase64.length());
        return new DetectImageCommand(userId, imageUrl, imageBase64, imageContentType, imageFileName);
    }

    public void onReplyDetectImageSuccess(DetectImageSuccess reply) {
        labels = reply.getLabels() == null ? new ArrayList<>() : reply.getLabels();
        log.info("saga_detect_image_success userId={} labelsCount={} labels={}",
                userId, labels.size(), labels);
    }

    public void onReplyDetectImageFail(DetectImageFail reply) {
        errorCode = reply.getErrorCode();
        errorMessage = reply.getMessage();
        log.warn("saga_detect_image_fail userId={} errorCode={} message={}",
                userId, errorCode, errorMessage);
        throw new IllegalStateException(errorMessage);
    }

    public ResolveVocabularyCommand makeResolveVocabularyCommand() {
        log.info("=============makeResolveVocabularyCommand=============");
        return ResolveVocabularyCommand.builder()
                .userId(userId)
                .labels(labels)
                .build();
    }

    public RollbackResolveVocabularyCommand makeRollbackResolveVocabularyCommand() {
        log.info("=============makeRollbackResolveVocabularyCommand=============");
        return RollbackResolveVocabularyCommand.builder()
                .userId(userId)
                .labels(labels)
                .vocabularies(vocabularies)
                .build();
    }

    public void onReplyResolveVocabularySuccess(ResolveVocabularySuccess reply) {
        log.info("=============onReplyResolveVocabularySuccess=============");
        vocabularies = reply.getVocabularies() == null ? new ArrayList<>() : reply.getVocabularies();
    }

    public void onReplyResolveVocabularyFail(ResolveVocabularyFail reply) {
        log.info("=============onReplyResolveVocabularyFail=============");
        errorCode = reply.getErrorCode();
        errorMessage = reply.getMessage();
        throw new IllegalStateException(errorMessage);
    }

    public AddUserVocabularyCommand makeAddUserVocabularyCommand() {
        log.info("=============makeAddUserVocabularyCommand=============");
        return AddUserVocabularyCommand.builder()
                .userId(userId)
                .vocabularies(vocabularies)
                .source(SOURCE_DETECTION)
                .build();
    }

    public RollbackAddUserVocabularyCommand makeRollbackAddUserVocabularyCommand() {
        log.info("=============makeRollbackAddUserVocabularyCommand=============");
        return RollbackAddUserVocabularyCommand.builder()
                .userId(userId)
                .addedWordIds(addedWordIds)
                .source(SOURCE_DETECTION)
                .build();
    }

    public void onReplyAddUserVocabularySuccess(AddUserVocabularySuccess reply) {
        log.info("=============onReplyAddUserVocabularySuccess=============");
        addedWordIds = reply.getAddedWordIds() == null ? new ArrayList<>() : reply.getAddedWordIds();
    }

    public void onReplyAddUserVocabularyFail(AddUserVocabularyFail reply) {
        log.info("=============onReplyAddUserVocabularyFail=============");
        errorCode = reply.getErrorCode();
        errorMessage = reply.getMessage();
        throw new IllegalStateException(errorMessage);
    }
}
