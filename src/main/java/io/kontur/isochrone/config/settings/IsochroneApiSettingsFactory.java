package io.kontur.isochrone.config.settings;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.PropertySource;

//@PropertySource("classpath:application.yaml")
@ConfigurationProperties(prefix = "isochrone-api")
public class IsochroneApiSettingsFactory {
    private String populationApi;
    private int calculationWorkersNumber;
    private int isochroneTimeLimitSeconds;
    private int isochroneIntervalSeconds;

    public String getPopulationApi() {
        return populationApi;
    }

    public void setPopulationApi(String populationApi) {
        this.populationApi = populationApi;
    }

    public int getCalculationWorkersNumber() {
        return calculationWorkersNumber;
    }

    public void setCalculationWorkersNumber(int calculationWorkersNumber) {
        this.calculationWorkersNumber = calculationWorkersNumber;
    }

    public int getIsochroneTimeLimitSeconds() {
        return isochroneTimeLimitSeconds;
    }

    public void setIsochroneTimeLimitSeconds(int isochroneTimeLimitSeconds) {
        this.isochroneTimeLimitSeconds = isochroneTimeLimitSeconds;
    }

    public int getIsochroneIntervalSeconds() {
        return isochroneIntervalSeconds;
    }

    public void setIsochroneIntervalSeconds(int isochroneIntervalSeconds) {
        this.isochroneIntervalSeconds = isochroneIntervalSeconds;
    }
}
