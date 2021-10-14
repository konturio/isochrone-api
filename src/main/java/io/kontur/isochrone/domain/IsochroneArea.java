package io.kontur.isochrone.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.apache.ibatis.annotations.AutomapConstructor;

@Data
@RequiredArgsConstructor //though it's included into @Data, its not generated because an (AllArgsConstructor) exists
public class IsochroneArea {
    private final Long id;
    private String geom;
    private int min;

    @AutomapConstructor //required for myBatis
    public IsochroneArea(Long id, String geom, int min) {
        this.id = id;
        this.geom = geom;
        this.min = min;
    }
}

