package com.EnglishApp.orchestrator.domain.command.learning;

import io.eventuate.tram.commands.common.Command;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RollbackAddUserVocabularyCommand implements Command {
    private Long userId;
    private List<Long> addedWordIds;
    private String source;
}
