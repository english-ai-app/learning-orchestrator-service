package com.EnglishApp.orchestrator.domain.message.content;

import lombok.*;
import java.io.Serializable;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class CreateManualVocabularySuccess implements Serializable { private Long wordId; }
