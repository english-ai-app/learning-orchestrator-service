package com.EnglishApp.orchestrator.domain.event;

import com.EnglishApp.orchestrator.domain.dto.ActionType;
import io.eventuate.tram.events.common.DomainEvent;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SagaRollbackEvent implements DomainEvent {
    private ActionType actionType;
    private String errorCode;
    private String message;
}
