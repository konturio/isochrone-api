package io.kontur.isochrone.config;

import io.bootique.annotation.BQConfig;
import io.bootique.annotation.BQConfigProperty;

@BQConfig("Isochrone API settings.")
public class IsochroneApiSettingsFactory {

    private String populationAPI;

    @BQConfigProperty
    public String getPopulationAPI() {
        return populationAPI;
    }

    public void setPopulationAPI(String populationAPI) {
        this.populationAPI = populationAPI;
    }
}
