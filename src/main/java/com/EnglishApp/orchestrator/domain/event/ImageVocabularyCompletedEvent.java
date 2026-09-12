package com.EnglishApp.orchestrator.domain.event;

import com.EnglishApp.orchestrator.domain.dto.ActionType;
import com.EnglishApp.orchestrator.domain.dto.DetectedLabelDTO;
import com.EnglishApp.orchestrator.domain.dto.DetectedVocabularyItemDTO;
import com.EnglishApp.orchestrator.domain.dto.VocabularyDTO;
import io.eventuate.tram.events.common.DomainEvent;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImageVocabularyCompletedEvent implements DomainEvent {
    private ActionType actionType;
    private String sagaId;
    private String message;
    private Long collectionId;
    private String source;
    private String tempImageKey;
    private List<DetectedLabelDTO> labels;
    private List<VocabularyDTO> vocabularies;
    private List<DetectedVocabularyItemDTO> items;
    private List<Long> addedWordIds;
}
