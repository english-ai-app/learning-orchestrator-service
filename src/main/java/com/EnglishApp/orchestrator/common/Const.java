package com.EnglishApp.orchestrator.common;

public final class Const {
    private Const() { }
    public static final String TRANSLATION_SOURCE = "TRANSLATION";
    public static final int EXAMPLE_COUNT = 4;
    public static final int SHORT_EXAMPLE_COUNT = 2;
    public static final int SHORT_MIN_WORDS = 5;
    public static final int SHORT_MAX_WORDS = 6;
    public static final int CONTEXT_MIN_WORDS = 7;
    public static final int EXAMPLE_MAX_WORDS = 12;
    public static final int DISTRACTOR_COUNT = 3;
    public static final java.util.Set<String> WORD_FORM_TYPES = java.util.Set.of(
            "BASE", "PLURAL", "PAST", "PAST_PARTICIPLE", "PRESENT_PARTICIPLE",
            "THIRD_PERSON_SINGULAR", "COMPARATIVE", "SUPERLATIVE", "OTHER");
}
