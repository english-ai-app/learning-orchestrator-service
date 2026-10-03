package com.EnglishApp.orchestrator.domain.command.content;

import io.eventuate.tram.commands.common.Command;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class RollbackCreateManualVocabularyCommand implements Command {
    private Long wordId;
}
