package com.cts.application.demo.model;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum ApplicationStatus {
    pending,
    approved,
    rejected,
    on_hold,
    in_review;

    @JsonCreator
    public static ApplicationStatus fromString(String value) {
        if (value == null) {
            return null;
        }
        return ApplicationStatus.valueOf(value.toLowerCase());
    }
}

