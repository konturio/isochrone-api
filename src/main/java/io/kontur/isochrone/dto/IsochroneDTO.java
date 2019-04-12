package io.kontur.isochrone.dto;

import java.util.UUID;

public class IsochroneDTO {

    private UUID id;
    private String points;
    private String shape;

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
}
