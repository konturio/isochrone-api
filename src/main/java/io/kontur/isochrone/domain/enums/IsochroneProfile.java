package io.kontur.isochrone.domain.enums;

import com.fasterxml.jackson.annotation.JsonCreator;

import java.util.Arrays;

public enum IsochroneProfile {
    FOOT("foot", 1.4), //5 kmh
    BICYCLE("bicycle", 4.15), //15 kmh
    CAR("car", 16.7), //60 kmh
    EMERGENCY("emergency", 16.7), //60 kmh //todo review
    MOTORBIKE("motorbike", 11.1); //40 kmh //todo review

    private final String profile;
    private final double maxSpeed;

    IsochroneProfile(String profile, double maxSpeed) {
        this.profile = profile;
        this.maxSpeed = maxSpeed;
    }

    @JsonCreator
    public static IsochroneProfile fromString(String name) {
        return Arrays.stream(IsochroneProfile.values())
                .filter(t -> t.profile.equals(name))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No enum constant " + name));
    }

    public double getMaxSpeed() {
        return maxSpeed;
    }

    @Override
    public String toString() {
        return profile;
    }
}
