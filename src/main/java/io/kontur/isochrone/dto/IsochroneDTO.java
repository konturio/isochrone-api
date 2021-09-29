package io.kontur.isochrone.dto;

import io.kontur.isochrone.domain.enums.OsrmProfile;

import java.util.List;
import java.util.UUID;

public class IsochroneDTO {
    private UUID id;
    private OsrmProfile osrmProfile = OsrmProfile.FOOT; //todo must be set in constructor //todo final
    private Boolean reversed = false; //todo must be set in constructor //todo final

    public void setOsrmProfile(OsrmProfile osrmProfile) {
        this.osrmProfile = osrmProfile;
    }

    public void setReversed(Boolean reversed) {
        this.reversed = reversed;
    }

    public void setMinutes(Integer minutes) {
        this.minutes = minutes;
    }

    private Integer minutes; //todo final
    private String points;
    private String shape;
    private List<Integer> steps;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public OsrmProfile getOsrmProfile() {
        return osrmProfile;
    }

    public Boolean getReversed() {
        return reversed;
    }

    public Integer getMinutes() {
        return minutes;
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

    public List<Integer> getSteps() {
        return steps;
    }

    public void setSteps(List<Integer> steps) {
        this.steps = steps;
    }
}
