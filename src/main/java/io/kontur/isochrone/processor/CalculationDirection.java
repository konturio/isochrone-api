package io.kontur.isochrone.processor;

import com.fasterxml.jackson.annotation.JsonCreator;

import java.util.Arrays;

public enum CalculationDirection {

    TO_POINT("toPoint"),
    FROM_POINT("fromPoint");

    private String value;

    CalculationDirection(String value) {
        this.value = value;
    }

    @JsonCreator
    public static CalculationDirection fromString(String name) {
        return Arrays.stream(CalculationDirection.values())
                .filter(t -> t.value.equals(name))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No enum constant " + name));
    }

    @Override
    public String toString() {
        return value;
    }
}
