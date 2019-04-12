package io.kontur.isochrone.domain;

import java.beans.Transient;
import java.util.UUID;

/**
 * Isochrone entity representation
 */
public class Isochrone {

    private UUID id;
    private boolean isCalculated;
    private String points;
    private String shape;
    private boolean isNew;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public boolean isCalculated() {
        return isCalculated;
    }

    public void setCalculated(boolean calculated) {
        isCalculated = calculated;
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

    @Transient
    public boolean isNew() {
        return isNew;
    }

    public void setNew(boolean aNew) {
        isNew = aNew;
    }
}
