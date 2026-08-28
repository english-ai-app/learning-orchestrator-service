package com.EnglishApp.orchestrator.tramsaga.state;

import com.EnglishApp.orchestrator.domain.command.AI.DetectImageCommand;
import com.EnglishApp.orchestrator.domain.dto.ImageVocabularyDTO;
import io.eventuate.tram.sagas.orchestration.SagaDefinition;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Getter
@Setter
@NoArgsConstructor
public class ImageVocabularyState {
    private Long userId;
    private String imageUrl;
    private Long detectionJobId;
    private boolean detectionCompleted;

    public ImageVocabularyState(ImageVocabularyDTO request) {

    }

    public DetectImageCommand createDetectImageCommand(ImageVocabularyState data) {
        return new DetectImageCommand(
                data.getUserId(),
                data.getImageUrl()
        );
    }
}
