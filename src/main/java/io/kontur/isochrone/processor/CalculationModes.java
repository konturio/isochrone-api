package io.kontur.isochrone.processor;

import java.util.Collection;
import java.util.Set;

public enum CalculationModes {

    WALKING_TIME("walking_time"),
    CAR_DISTANCE("car_distance"),
    EMERGENCY_DISTANCE("emergency_distance");

    public final String name;

    CalculationModes(String name) {
        this.name = name;
    }

    public static Collection<String> getModeNames() {
        return Set.of(WALKING_TIME.name, CAR_DISTANCE.name, EMERGENCY_DISTANCE.name);
    }
}
