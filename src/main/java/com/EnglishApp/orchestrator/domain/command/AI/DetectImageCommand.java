package com.EnglishApp.orchestrator.domain.command.AI;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DetectImageCommand  {
    private Long userId;
    private String imageUrl;
}
