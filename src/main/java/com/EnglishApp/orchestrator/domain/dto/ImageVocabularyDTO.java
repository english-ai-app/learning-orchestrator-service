package com.EnglishApp.orchestrator.domain.dto;

import com.EnglishApp.orchestrator.common.DataUtil;
import lombok.Data;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;

@Data
public class ImageVocabularyDTO {
    @NotNull
    private Long userId;

    private String imageUrl;

    private String imageBase64;

    private String imageContentType;

    private String imageFileName;

    private Long collectionId;

    private String tempImageKey;

    @AssertTrue(message = "imageUrl or imageBase64 is required")
    public boolean hasImageSource() {
        return DataUtil.hasText(imageUrl) || DataUtil.hasText(imageBase64);
    }

}
