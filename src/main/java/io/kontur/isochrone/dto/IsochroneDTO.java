package io.kontur.isochrone.dto;

import io.kontur.isochrone.processor.CalculationDirection;
import io.kontur.isochrone.processor.CalculationMode;
import io.kontur.isochrone.processor.CalculationProfile;

import java.util.List;
import java.util.UUID;

public class IsochroneDTO {

    private UUID id;
    private String points;
    private String shape;
    private CalculationProfile profile = CalculationProfile.WALKING;
    private CalculationMode iso = CalculationMode.TIME;
    private CalculationDirection direction = CalculationDirection.TO_POINT;
    private List<Integer> steps;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getPoints() {
        return points;
    }

    public void setPoints(String points) {
        this.points = points;
    }

    public String getShape() {
        return shape;
    }

    public void setShape(String shape) {
        this.shape = shape;
    }

    public CalculationProfile getProfile() {
        return profile;
    }

    public void setProfile(CalculationProfile profile) {
        this.profile = profile;
    }

    public CalculationMode getIso() {
        return iso;
    }

    public void setIso(CalculationMode iso) {
        this.iso = iso;
    }

    public CalculationDirection getDirection() {
        return direction;
    }

    public void setDirection(CalculationDirection direction) {
        this.direction = direction;
    }

    public List<Integer> getSteps() {
        return steps;
    }

    public void setSteps(List<Integer> steps) {
        this.steps = steps;
    }
}
