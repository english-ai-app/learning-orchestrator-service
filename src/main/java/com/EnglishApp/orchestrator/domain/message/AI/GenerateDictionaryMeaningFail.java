package com.EnglishApp.orchestrator.domain.message.AI;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GenerateDictionaryMeaningFail implements Serializable {
    private String errorCode;
    private String message;
}
