package io.kontur.isochrone.domain;

import java.util.UUID;

/**
 * User point entity representation
 */
public class UserPoint {

    private UUID id;
    private boolean isCalculated;
    private String geom;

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

    public String getGeom() {
        return geom;
    }

    public void setGeom(String geom) {
        this.geom = geom;
    }
}
