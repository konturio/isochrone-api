package io.kontur.isochrone.dto;

import lombok.Data;

@Data
public class IsochroneVoronoiDTO {
    private String geom;
    private int min;
    private String pointCoord;
}
