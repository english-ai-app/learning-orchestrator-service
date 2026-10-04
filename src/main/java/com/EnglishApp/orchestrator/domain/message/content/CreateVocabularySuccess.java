package com.EnglishApp.orchestrator.domain.message.content;

import lombok.*;
import java.io.Serializable;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class CreateVocabularySuccess implements Serializable { private Long wordId; }
