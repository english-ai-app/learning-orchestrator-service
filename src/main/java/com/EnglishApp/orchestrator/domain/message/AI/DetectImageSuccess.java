package com.EnglishApp.orchestrator.domain.message.AI;

import com.EnglishApp.orchestrator.domain.dto.DetectedLabelDTO;
import lombok.*;

import java.io.Serializable;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DetectImageSuccess implements Serializable {
    private List<DetectedLabelDTO> labels;
}
