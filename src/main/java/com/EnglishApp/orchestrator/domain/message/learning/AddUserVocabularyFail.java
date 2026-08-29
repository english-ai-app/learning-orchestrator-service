package com.EnglishApp.orchestrator.domain.message.learning;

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
public class AddUserVocabularyFail implements Serializable {
    private String errorCode;
    private String message;
}
