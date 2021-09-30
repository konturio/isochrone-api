package io.kontur.isochrone.settings;

import io.kontur.isochrone.domain.enums.OsrmProfile;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;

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

    @Bean
    @Qualifier("enabledOsrmProfiles")
    public ArrayList<OsrmProfile> enabledOsrmProfiles(@Value("${isochroneAPI.enabledOsrmProfiles}")
                                                                  String enabledOsrmProfiles) {
        ArrayList<OsrmProfile> profiles = new ArrayList<>();
        if (StringUtils.isNotBlank(enabledOsrmProfiles)) {
            Arrays.stream(enabledOsrmProfiles.split(",")).forEach(it ->
                    profiles.add(OsrmProfile.fromString(it.trim()))
            );
        } else {
            throw new RuntimeException("isochroneAPI.enabledOsrmProfiles must be specified!");
        }
        return profiles;
    }
}
