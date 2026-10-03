package com.EnglishApp.orchestrator.domain.message.content;

import lombok.*;
import java.io.Serializable;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class CreateManualVocabularyFail implements Serializable { private String errorCode; private String message; }
