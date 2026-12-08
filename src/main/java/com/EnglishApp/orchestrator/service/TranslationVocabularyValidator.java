package com.EnglishApp.orchestrator.service;

import com.EnglishApp.orchestrator.common.Const;
import com.EnglishApp.orchestrator.common.DataUtil;
import com.EnglishApp.orchestrator.domain.dto.CreateVocabularyRequest;
import com.EnglishApp.orchestrator.domain.dto.VocabularyExampleInput;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

@Component
public class TranslationVocabularyValidator {
    public void validate(CreateVocabularyRequest request) {
        if (DataUtil.isNullOrEmpty(request.getMeaningVi()) || DataUtil.isNullOrEmpty(request.getDefinition())
                || DataUtil.isNullOrEmpty(request.getIpa()) || DataUtil.isNullOrEmpty(request.getPartOfSpeech())
                || DataUtil.isNullOrEmpty(request.getWordForm())
                || !Const.WORD_FORM_TYPES.contains(DataUtil.trimToEmpty(request.getWordFormType()))
                || request.getExampleSentences() == null || request.getExampleSentences().size() != Const.EXAMPLE_COUNT
                || !validOptions(request.getDistractorWords()) || !validOptions(request.getWordFormDistractorWords())
                || request.getSynonyms() == null || request.getSynonyms().size() > 2
                || request.getSynonyms().stream().anyMatch(DataUtil::isNullOrEmpty)) {
            throw invalid();
        }
        HashSet<String> seen = new HashSet<>();
        Pattern wordForm = Pattern.compile("(?iu)(?<![\\p{L}\\p{N}])"
                + Pattern.quote(request.getWordForm().trim()) + "(?![\\p{L}\\p{N}])");
        for (int index = 0; index < request.getExampleSentences().size(); index++) {
            VocabularyExampleInput example = request.getExampleSentences().get(index);
            if (example == null || DataUtil.isNullOrEmpty(example.getSentence())
                    || DataUtil.isNullOrEmpty(example.getTranslation())) {
                throw invalid();
            }
            int count = example.getSentence().trim().split("\\s+").length;
            int minimum = index < Const.SHORT_EXAMPLE_COUNT ? Const.SHORT_MIN_WORDS : Const.CONTEXT_MIN_WORDS;
            int maximum = index < Const.SHORT_EXAMPLE_COUNT ? Const.SHORT_MAX_WORDS : Const.EXAMPLE_MAX_WORDS;
            if (count < minimum || count > maximum
                    || !wordForm.matcher(example.getSentence()).find()
                    || !seen.add(example.getSentence().trim().toLowerCase(Locale.ROOT))) {
                throw invalid();
            }
        }
    }

    private boolean validOptions(List<String> options) {
        return options != null && options.size() == Const.DISTRACTOR_COUNT
                && options.stream().noneMatch(DataUtil::isNullOrEmpty)
                && options.stream().map(value -> value.trim().toLowerCase(Locale.ROOT)).distinct().count()
                == Const.DISTRACTOR_COUNT;
    }

    private ResponseStatusException invalid() {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "Translation vocabulary must include IPA, definition, word form, distractors and four valid examples");
    }
}
