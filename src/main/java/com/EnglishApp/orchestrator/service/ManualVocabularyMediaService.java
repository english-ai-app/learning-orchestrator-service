package com.EnglishApp.orchestrator.service;

import org.springframework.web.multipart.MultipartFile;

public interface ManualVocabularyMediaService {
    void upload(Long userVocabularyId, Long userId, MultipartFile file);
}
