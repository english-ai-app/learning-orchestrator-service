package com.EnglishApp.orchestrator.domain.message.content;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResolveVocabularyFail implements Serializable {
    private String errorCode;
    private String message;
}
