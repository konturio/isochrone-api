package io.kontur.isochrone.dto;

import lombok.Data;

@Data
public class PopulationApiOutputDTO {
    private String id;
    private Statistic statistic;

    @Data
    public static class Statistic {
        private Integer population;
        private Integer urban;
    }
}
