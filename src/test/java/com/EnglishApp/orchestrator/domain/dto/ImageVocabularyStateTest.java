package com.EnglishApp.orchestrator.domain.dto;

import com.EnglishApp.orchestrator.domain.message.AI.GenerateDictionaryMeaningSuccess;
import com.EnglishApp.orchestrator.tramsaga.state.VocabularyCreationState;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ImageVocabularyStateTest {
    @Test
    void passesGeneratedMetadataToContentAndUserImageAndCollectionsToLearning() {
        var state = new VocabularyCreationState(CreateVocabularyRequest.builder()
                .userId(7L).wordText("chair").source("IMAGE").exampleSentences(List.of())
                .imageUrl("user-vocab/7/photo.jpg").collectionId(11L).collectionIds(List.of(11L, 12L)).build());
        assertTrue(state.requiresAiGeneration());
        assertEquals("IMAGE", state.makeGenerateDictionaryMeaningCommand().getSource());
        state.onDictionaryMeaningGenerated(GenerateDictionaryMeaningSuccess.builder()
                .meaningVi("cái ghế").ipa("tʃeə").definition("A seat.").partOfSpeech("noun")
                .wordForm("chair").wordFormType("BASE").distractorWords("table, lamp, shelf").build());
        assertEquals("tʃeə", state.makeContentCommand().getIpa());
        assertEquals("cái ghế", state.makeContentCommand().getMeaningVi());
        assertEquals("chair", state.makeContentCommand().getWordForm());
        assertEquals(List.of(11L, 12L), state.makeLearningCommand().getCollectionIds());
        assertEquals("user-vocab/7/photo.jpg", state.makeLearningCommand().getImageUrl());
    }
}
