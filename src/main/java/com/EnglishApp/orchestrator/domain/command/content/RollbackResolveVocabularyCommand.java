package com.EnglishApp.orchestrator.domain.command.content;

import com.EnglishApp.orchestrator.domain.dto.DetectedLabelDTO;
import com.EnglishApp.orchestrator.domain.dto.VocabularyDTO;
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
public class RollbackResolveVocabularyCommand implements Command {
    private Long userId;
    private List<DetectedLabelDTO> labels;
    private List<VocabularyDTO> vocabularies;
}
