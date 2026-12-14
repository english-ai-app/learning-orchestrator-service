package com.EnglishApp.orchestrator.domain.command.learning;

import io.eventuate.tram.commands.common.Command;
import lombok.*;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CreateUserVocabularyCommand implements Command {
    private Long userId;
    private Long wordId;
    private Long collectionId;
    private List<Long> collectionIds;
    private String source;
    private String imageUrl;
}
