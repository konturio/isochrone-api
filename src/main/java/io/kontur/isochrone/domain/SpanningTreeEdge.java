package io.kontur.isochrone.domain;

import java.util.UUID;

public class SpanningTreeEdge {

    private String lineGeometry;
    private UUID pointID;
    private Double endDistance;

    public SpanningTreeEdge(String lineGeometry, UUID pointID, Double endDistance) {
        this.lineGeometry = lineGeometry;
        this.pointID = pointID;
        this.endDistance = endDistance;
    }

    public String getLineGeometry() {
        return lineGeometry;
    }

    public void setLineGeometry(String lineGeometry) {
        this.lineGeometry = lineGeometry;
    }

    public UUID getPointID() {
        return pointID;
    }

    public void setPointID(UUID pointID) {
        this.pointID = pointID;
    }

    public Double getEndDistance() {
        return endDistance;
    }

    public void setEndDistance(Double endDistance) {
        this.endDistance = endDistance;
    }
}
