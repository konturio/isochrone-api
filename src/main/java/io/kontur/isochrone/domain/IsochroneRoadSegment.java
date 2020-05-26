package io.kontur.isochrone.domain;

import java.util.UUID;

public class IsochroneRoadSegment {

    private Long segmentId;
    private String segmentGeometry;
    private String pointGeometry;
    private UUID pointId;

    public Long getSegmentId() {
        return segmentId;
    }

    public void setSegmentId(Long segmentId) {
        this.segmentId = segmentId;
    }

    public String getSegmentGeometry() {
        return segmentGeometry;
    }

    public void setSegmentGeometry(String segmentGeometry) {
        this.segmentGeometry = segmentGeometry;
    }

    public String getPointGeometry() {
        return pointGeometry;
    }

    public void setPointGeometry(String pointGeometry) {
        this.pointGeometry = pointGeometry;
    }

    public UUID getPointId() {
        return pointId;
    }

    public void setPointId(UUID pointId) {
        this.pointId = pointId;
    }
}
