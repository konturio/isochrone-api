package io.kontur.isochrone.domain.enums;

import com.fasterxml.jackson.annotation.JsonCreator;

import java.util.Arrays;

public enum OsrmProfile {
    FOOT("foot"),
    BICYCLE("bicycle"),
    CAR("car"),
    EMERGENCY("emergency"),
    MOTORBIKE("motorbike");

    private final String profile;

    OsrmProfile(String profile) {
        this.profile = profile;
    }

    @JsonCreator
    public static OsrmProfile fromString(String name) {
        return Arrays.stream(OsrmProfile.values())
                .filter(t -> t.profile.equals(name))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No enum constant " + name));
    }

    @Override
    public String toString() {
        return profile;
    }
}
