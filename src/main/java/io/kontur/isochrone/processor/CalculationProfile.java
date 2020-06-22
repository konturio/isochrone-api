package io.kontur.isochrone.processor;

import com.fasterxml.jackson.annotation.JsonCreator;

import java.util.Arrays;

public enum CalculationProfile {

    WALKING("walking"),
    CAR("car"),
    CAR_EMERGENCY("carEmergency");

    private String value;

    CalculationProfile(String value) {
        this.value = value;
    }

    @JsonCreator
    public static CalculationProfile fromString(String name) {
        return Arrays.stream(CalculationProfile.values())
                .filter(t -> t.value.equals(name))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No enum constant " + name));
    }

    @Override
    public String toString() {
        return value;
    }
}
