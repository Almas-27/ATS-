package com.ats.entity.enums;

import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

/**
 * Defines allowed recruitment workflow transitions.
 * Centralizing the state machine here prevents illegal jumps
 * (e.g., jumping from REJECTED back to SELECTED).
 */
public enum ApplicationStatus {
    APPLIED,
    SHORTLISTED,
    INTERVIEW_SCHEDULED,
    SELECTED,
    REJECTED;

    private static final Map<ApplicationStatus, Set<ApplicationStatus>> ALLOWED_TRANSITIONS =
            new EnumMap<>(ApplicationStatus.class);

    static {
        ALLOWED_TRANSITIONS.put(APPLIED, Set.of(SHORTLISTED, INTERVIEW_SCHEDULED, REJECTED));
        ALLOWED_TRANSITIONS.put(SHORTLISTED, Set.of(INTERVIEW_SCHEDULED, SELECTED, REJECTED));
        ALLOWED_TRANSITIONS.put(INTERVIEW_SCHEDULED, Set.of(INTERVIEW_SCHEDULED, SELECTED, REJECTED));
        ALLOWED_TRANSITIONS.put(SELECTED, Set.of());
        ALLOWED_TRANSITIONS.put(REJECTED, Set.of());
    }

    public boolean canTransitionTo(ApplicationStatus target) {
        return ALLOWED_TRANSITIONS.getOrDefault(this, Set.of()).contains(target);
    }

    public Set<ApplicationStatus> allowedNextStatuses() {
        return ALLOWED_TRANSITIONS.getOrDefault(this, Set.of());
    }
}
