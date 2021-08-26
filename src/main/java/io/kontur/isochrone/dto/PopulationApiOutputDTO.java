package io.kontur.isochrone.dto;

public class PopulationApiOutputDTO {

    private String id;
    private Statistic statistic;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Statistic getStatistic() {
        return statistic;
    }

    public void setStatistic(Statistic statistic) {
        this.statistic = statistic;
    }

    public static class Statistic {

        private Integer population;

        private Integer urban;

        public Integer getPopulation() {
            return population;
        }

        public void setPopulation(Integer population) {
            this.population = population;
        }

        public Integer getUrban() {
            return urban;
        }

        public void setUrban(Integer urban) {
            this.urban = urban;
        }

    }
}
