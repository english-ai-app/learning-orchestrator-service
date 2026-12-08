package com.EnglishApp.orchestrator.domain.dto;

import com.EnglishApp.orchestrator.tramsaga.state.VocabularyCreationState;
import com.EnglishApp.orchestrator.service.TranslationVocabularyValidator;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class TranslationVocabularyStateTest {
    @Test
    void legacyManualDictionaryAndPersistedStatesStillRequireAi() {
        for (String source : List.of("MANUAL", "DICTIONARY")) {
            assertTrue(new VocabularyCreationState(CreateVocabularyRequest.builder().source(source).build()).requiresAiGeneration());
        }
        assertTrue(new VocabularyCreationState().requiresAiGeneration());
    }

    @Test
    void translationSkipsAiAndPreservesPreviewMetadata() {
        var request = CreateVocabularyRequest.builder().source("TRANSLATION").wordText("run")
                .meaningVi("chạy").ipa("rʌn").wordForm("runs").wordFormType("THIRD_PERSON_SINGULAR").build();
        var state = new VocabularyCreationState(request);
        assertFalse(state.requiresAiGeneration());
        assertEquals("runs", state.makeContentCommand().getWordForm());
        assertEquals("rʌn", state.makeContentCommand().getIpa());
    }

    @Test
    void rejectsIncompletePreparedTranslationBeforeStartingSaga() {
        var request = CreateVocabularyRequest.builder().source("TRANSLATION").wordText("run")
                .exampleSentences(List.of()).build();
        assertThrows(ResponseStatusException.class, () -> new TranslationVocabularyValidator().validate(request));
    }
}
