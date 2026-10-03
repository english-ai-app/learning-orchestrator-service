package com.EnglishApp.orchestrator.domain.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Arrays;

public enum ActionType {
    IMAGE_VOCABULARY("IMAGE_VOCABULARY"),
    MANUAL_VOCABULARY("MANUAL_VOCABULARY");

    private final String code;

    ActionType(String code) {
        this.code = code;
    }

    @JsonCreator
    public static ActionType typeOfCode(String code) {
        return Arrays.stream(values())
                .filter(actionType -> actionType.code.equals(code))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unsupported action type code " + code));
    }

    @JsonValue
    public String toCode() {
        return code;
    }
}
