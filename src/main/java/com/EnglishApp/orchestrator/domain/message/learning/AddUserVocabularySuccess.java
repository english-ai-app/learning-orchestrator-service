package com.EnglishApp.orchestrator.domain.message.learning;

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
public class AddUserVocabularySuccess implements Serializable {
    private List<Long> addedWordIds;
}
