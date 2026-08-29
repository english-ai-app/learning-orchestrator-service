package com.EnglishApp.orchestrator.domain.message.AI;

import lombok.*;

import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DetectImageFail implements Serializable {
    private String errorCode;
    private String message;
}
