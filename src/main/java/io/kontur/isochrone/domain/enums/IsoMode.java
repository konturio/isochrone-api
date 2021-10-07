package io.kontur.isochrone.domain.enums;

import com.fasterxml.jackson.annotation.JsonCreator;

import java.util.Arrays;

public enum IsoMode { // todo #7370 add to database

    TIME("time"),
    DISTANCE("distance");

    private String value;

    IsoMode(String value) {
        this.value = value;
    }

    @JsonCreator
    public static IsoMode fromString(String name) {
        return Arrays.stream(IsoMode.values())
                .filter(t -> t.value.equals(name))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No enum constant " + name));
    }

    @Override
    public String toString() {
        return value;
    }
}
