package io.kontur.isochrone.processor;

import com.fasterxml.jackson.annotation.JsonCreator;

import java.util.Arrays;

public enum CalculationMode {

    TIME("time"),
    DISTANCE("distance");

    private String value;

    CalculationMode(String value) {
        this.value = value;
    }

    @JsonCreator
    public static CalculationMode fromString(String name) {
        return Arrays.stream(CalculationMode.values())
                .filter(t -> t.value.equals(name))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No enum constant " + name));
    }

    @Override
    public String toString() {
        return value;
    }
}
