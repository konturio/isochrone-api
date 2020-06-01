package io.kontur.isochrone.domain;

public class CalculationQueueEntity {

    private long segId;
    private String geometry;
    private String pointCoordinates;

    public long getSegId() {
        return segId;
    }

    public void setSegId(long segId) {
        this.segId = segId;
    }

    public String getGeometry() {
        return geometry;
    }

    public void setGeometry(String geometry) {
        this.geometry = geometry;
    }

    public String getPointCoordinates() {
        return pointCoordinates;
    }

    public void setPointCoordinates(String pointCoordinates) {
        this.pointCoordinates = pointCoordinates;
    }
}
