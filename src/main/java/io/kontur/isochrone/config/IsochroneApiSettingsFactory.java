package io.kontur.isochrone.config;

import io.bootique.annotation.BQConfig;
import io.bootique.annotation.BQConfigProperty;
import io.kontur.isochrone.service.RoutingService;
import io.kontur.isochrone.service.RoutingServiceImpl;

@BQConfig("Isochrone API settings.")
public class IsochroneApiSettingsFactory {

    private String populationAPI;
    private String routerAPI;
    private Integer calculationWorkersNumber = 1;
    private Integer isochroneTimeLimitSeconds = 2 * 60 * 60; // 120 minute
    private Integer isochroneIntervalSeconds = 5 * 60; // 5 minute

    public String getPopulationAPI() {
        return populationAPI;
    }

    @BQConfigProperty("Link to Population API")
    public void setPopulationAPI(String populationAPI) {
        this.populationAPI = populationAPI;
    }

    @BQConfigProperty("Link to Router API")
    public void setRouterAPI(String routerAPI) {
        this.routerAPI = routerAPI;
    }

    public Integer getCalculationWorkersNumber() {
        return calculationWorkersNumber;
    }

    @BQConfigProperty("Number of pooled workers for isochrone calculation")
    public void setCalculationWorkersNumber(Integer calculationWorkersNumber) {
        this.calculationWorkersNumber = calculationWorkersNumber;
    }

    public Integer getIsochroneTimeLimitSeconds() {
        return isochroneTimeLimitSeconds;
    }

    @BQConfigProperty("Length of calculated isochrone in seconds. 7200 seconds by default (120 minutes)")
    public void setIsochroneTimeLimitSeconds(Integer isochroneTimeLimitSeconds) {
        this.isochroneTimeLimitSeconds = isochroneTimeLimitSeconds;
    }

    public Integer getIsochroneIntervalSeconds() {
        return isochroneIntervalSeconds;
    }

    @BQConfigProperty("Isochrone split interval in seconds. 300 seconds by default (5 minutes)")
    public void setIsochroneIntervalSeconds(Integer isochroneIntervalSeconds) {
        this.isochroneIntervalSeconds = isochroneIntervalSeconds;
    }

    public RoutingService createRoutingService() {
        return new RoutingServiceImpl(routerAPI);
    }
}
