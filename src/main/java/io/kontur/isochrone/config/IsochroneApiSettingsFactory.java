package io.kontur.isochrone.config;

import io.bootique.annotation.BQConfig;
import io.bootique.annotation.BQConfigProperty;

@BQConfig("Isochrone API settings.")
public class IsochroneApiSettingsFactory {

    private String populationAPI;
    private Integer calculationWorkersNumber = 1;
    private Integer isochroneTimeLimitSeconds = 2 * 60 * 60; // 120 minute
    private Integer isochroneIntervalSeconds = 5 * 60; // 5 minute

    @BQConfigProperty
    public String getPopulationAPI() {
        return populationAPI;
    }

    public void setPopulationAPI(String populationAPI) {
        this.populationAPI = populationAPI;
    }

    @BQConfigProperty
    public Integer getCalculationWorkersNumber() {
        return calculationWorkersNumber;
    }

    public void setCalculationWorkersNumber(Integer calculationWorkersNumber) {
        this.calculationWorkersNumber = calculationWorkersNumber;
    }

    @BQConfigProperty
    public Integer getIsochroneTimeLimitSeconds() {
        return isochroneTimeLimitSeconds;
    }

    public void setIsochroneTimeLimitSeconds(Integer isochroneTimeLimitSeconds) {
        this.isochroneTimeLimitSeconds = isochroneTimeLimitSeconds;
    }

    @BQConfigProperty
    public Integer getIsochroneIntervalSeconds() {
        return isochroneIntervalSeconds;
    }

    public void setIsochroneIntervalSeconds(Integer isochroneIntervalSeconds) {
        this.isochroneIntervalSeconds = isochroneIntervalSeconds;
    }
}
