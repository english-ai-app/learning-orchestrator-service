package com.EnglishApp.orchestrator.domain.message.learning;

import lombok.*;
import java.io.Serializable;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class CreateUserVocabularySuccess implements Serializable { private Long userVocabularyId; }
