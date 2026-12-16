package com.reloop.waste.domain;

import com.reloop.common.InvalidStateTransitionException;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

import static com.reloop.waste.domain.MaterialLifecycleState.*;

public final class MaterialStateMachine {

    private static final Map<MaterialLifecycleState, Set<MaterialLifecycleState>> ALLOWED =
            new EnumMap<>(MaterialLifecycleState.class);

    static {
        ALLOWED.put(CREATED, EnumSet.of(CLASSIFIED, CANCELLED));
        ALLOWED.put(CLASSIFIED, EnumSet.of(VERIFICATION_PENDING, VERIFIED, COMPLIANCE_HOLD, CANCELLED));
        ALLOWED.put(VERIFICATION_PENDING, EnumSet.of(VERIFIED, REJECTED, COMPLIANCE_HOLD));
        ALLOWED.put(VERIFIED, EnumSet.of(PUBLISHED, COMPLIANCE_HOLD, CANCELLED));
        ALLOWED.put(PUBLISHED, EnumSet.of(NEGOTIATION, RESERVED, CONTRACTED, COMPLIANCE_HOLD, CANCELLED));
        ALLOWED.put(NEGOTIATION, EnumSet.of(PUBLISHED, RESERVED, CONTRACTED, CANCELLED));
        ALLOWED.put(RESERVED, EnumSet.of(CONTRACTED, PUBLISHED, CANCELLED));
        ALLOWED.put(CONTRACTED, EnumSet.of(PICKUP_SCHEDULED, IN_TRANSIT, PUBLISHED, CANCELLED, DISPUTED));
        ALLOWED.put(PICKUP_SCHEDULED, EnumSet.of(IN_TRANSIT, DISPUTED, CANCELLED));
        ALLOWED.put(IN_TRANSIT, EnumSet.of(DELIVERED, DISPUTED));
        ALLOWED.put(DELIVERED, EnumSet.of(PROCESSED, DISPUTED));
        ALLOWED.put(PROCESSED, EnumSet.of(CERTIFIED, DISPUTED));
        ALLOWED.put(DISPUTED, EnumSet.of(DELIVERED, PROCESSED, PUBLISHED, CANCELLED));
        ALLOWED.put(COMPLIANCE_HOLD, EnumSet.of(VERIFICATION_PENDING, VERIFIED, REJECTED, CANCELLED));
        ALLOWED.put(CERTIFIED, EnumSet.noneOf(MaterialLifecycleState.class));
        ALLOWED.put(REJECTED, EnumSet.noneOf(MaterialLifecycleState.class));
        ALLOWED.put(CANCELLED, EnumSet.noneOf(MaterialLifecycleState.class));
    }

    private MaterialStateMachine() {}

    public static void validateTransition(MaterialLifecycleState from, MaterialLifecycleState to) {
        Set<MaterialLifecycleState> targets = ALLOWED.getOrDefault(from, EnumSet.noneOf(MaterialLifecycleState.class));
        if (!targets.contains(to)) {
            throw new InvalidStateTransitionException(
                    "Invalid material lifecycle transition from " + from + " to " + to);
        }
    }
}
