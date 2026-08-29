package com.EnglishApp.orchestrator.domain.command.learning;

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
public class AddUserVocabularyCommand implements Command {
    private Long userId;
    private List<VocabularyDTO> vocabularies;
    private String source;
}
