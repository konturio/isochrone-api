package io.kontur.isochrone.settings;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "isochrone-api")
public class IsochroneApiSettingsFactory {
    private String populationApi;
    private int calculationWorkersNumber;
    private int isochroneTimeLimitSeconds;
    private int isochroneIntervalSeconds;

    @Bean
    @Qualifier("populationApi")
    public String getPopulationApi() {
        return populationApi;
    }

    public void setPopulationApi(String populationApi) {
        this.populationApi = populationApi;
    }

    @Bean
    @Qualifier("calculationWorkersNumber")
    public int getCalculationWorkersNumber() {
        return calculationWorkersNumber;
    }

    public void setCalculationWorkersNumber(int calculationWorkersNumber) {
        this.calculationWorkersNumber = calculationWorkersNumber;
    }

    @Bean
    @Qualifier("isochroneTimeLimitSeconds")
    public int getIsochroneTimeLimitSeconds() {
        return isochroneTimeLimitSeconds;
    }

    public void setIsochroneTimeLimitSeconds(int isochroneTimeLimitSeconds) {
        this.isochroneTimeLimitSeconds = isochroneTimeLimitSeconds;
    }

    @Bean
    @Qualifier("isochroneIntervalSeconds")
    public int getIsochroneIntervalSeconds() {
        return isochroneIntervalSeconds;
    }

    public void setIsochroneIntervalSeconds(int isochroneIntervalSeconds) {
        this.isochroneIntervalSeconds = isochroneIntervalSeconds;
    }
}
