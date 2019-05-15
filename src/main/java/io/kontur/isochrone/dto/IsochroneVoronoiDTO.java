package io.kontur.isochrone.dto;

public class IsochroneVoronoiDTO {

    private String geom;
    private int min;
    private String pointCoord;

    public String getGeom() {
        return geom;
    }

    public void setGeom(String geom) {
        this.geom = geom;
    }

    public int getMin() {
        return min;
    }

    public void setMin(int min) {
        this.min = min;
    }

    public String getPointCoord() {
        return pointCoord;
    }

    public void setPointCoord(String pointCoord) {
        this.pointCoord = pointCoord;
    }
}
