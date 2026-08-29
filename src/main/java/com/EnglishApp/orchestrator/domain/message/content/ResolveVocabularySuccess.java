package com.EnglishApp.orchestrator.domain.message.content;

import com.EnglishApp.orchestrator.domain.dto.VocabularyDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResolveVocabularySuccess implements Serializable {
    private List<VocabularyDTO> vocabularies;
}
