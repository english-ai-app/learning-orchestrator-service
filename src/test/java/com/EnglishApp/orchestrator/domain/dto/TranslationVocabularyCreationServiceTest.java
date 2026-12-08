package com.EnglishApp.orchestrator.domain.dto;

import com.EnglishApp.orchestrator.service.Impl.VocabularyCreationServiceImpl;
import com.EnglishApp.orchestrator.service.TranslationVocabularyValidator;
import com.EnglishApp.orchestrator.tramsaga.SagaCompletableTable;
import com.EnglishApp.orchestrator.tramsaga.VocabularyCreationSaga;
import com.EnglishApp.orchestrator.tramsaga.state.VocabularyCreationState;
import io.eventuate.tram.sagas.orchestration.SagaInstance;
import io.eventuate.tram.sagas.orchestration.SagaInstanceFactory;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TranslationVocabularyCreationServiceTest {
    @Test
    void preservesExistingCommaSeparatedExerciseDataWhenStartingPreparedSaga() {
        var saga = mock(VocabularyCreationSaga.class);
        var factory = mock(SagaInstanceFactory.class);
        var instance = mock(SagaInstance.class);
        when(instance.getId()).thenReturn("translation-saga");
        when(factory.create(eq(saga), any(VocabularyCreationState.class))).thenReturn(instance);
        var service = new VocabularyCreationServiceImpl(saga, factory, mock(SagaCompletableTable.class),
                new TranslationVocabularyValidator());
        var request = CreateVocabularyRequest.builder().source("TRANSLATION").wordText("run")
                .meaningVi("chạy").definition("Move quickly on foot").ipa("rʌn").partOfSpeech("verb")
                .wordForm("runs").wordFormType("THIRD_PERSON_SINGULAR").collectionId(12L).userId(7L)
                .distractorWords(List.of("walk", "jump", "sit"))
                .wordFormDistractorWords(List.of("walks", "jumps", "sits")).synonyms(List.of("jog"))
                .exampleSentences(List.of(
                        example("She runs before work today."), example("Our friend runs beside the river."),
                        example("She runs through the park before work."), example("He runs around the lake with friends.")))
                .build();

        service.create(request);

        var state = ArgumentCaptor.forClass(VocabularyCreationState.class);
        verify(factory).create(eq(saga), state.capture());
        assertFalse(state.getValue().requiresAiGeneration());
        assertEquals("walk, jump, sit", state.getValue().makeContentCommand().getDistractorWords());
        assertEquals("walks, jumps, sits", state.getValue().makeContentCommand().getWordFormDistractorWords());
        assertEquals("jog", state.getValue().makeContentCommand().getSynonyms());
        assertEquals(12L, state.getValue().makeLearningCommand().getCollectionId());
    }

    private VocabularyExampleInput example(String sentence) {
        return VocabularyExampleInput.builder().sentence(sentence).translation("Câu dịch tiếng Việt.").sourceType("AI").build();
    }
}
