package io.kontur.isochrone.settings;

import io.kontur.isochrone.domain.enums.IsochroneProfile;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
    private static final Logger LOG = LoggerFactory.getLogger(IsochroneApiSettingsFactory.class);
    private String populationApi;
    private int calculationWorkersNumber;
    private int isochroneTimeLimitSeconds;
    private int isochroneIntervalSeconds;
    private IsochroneProfile overrideIsochroneProfile;
    private Boolean overrideReversedIsochrone;

    @Bean
    @Qualifier("populationApi")
    public String getPopulationApi() {
        LOG.info("Using populationApi: {}", populationApi);
        return populationApi;
    }

    public void setPopulationApi(String populationApi) {
        this.populationApi = populationApi;
    }

    @Bean
    @Qualifier("calculationWorkersNumber")
    public int getCalculationWorkersNumber() {
        LOG.info("Using calculationWorkersNumber: {}", calculationWorkersNumber);
        return calculationWorkersNumber;
    }

    public void setCalculationWorkersNumber(int calculationWorkersNumber) {
        this.calculationWorkersNumber = calculationWorkersNumber;
    }

    @Bean
    @Qualifier("isochroneTimeLimitSeconds")
    public int getIsochroneTimeLimitSeconds() {
        LOG.info("Using isochroneTimeLimitSeconds: {}", isochroneTimeLimitSeconds);
        return isochroneTimeLimitSeconds;
    }

    public void setIsochroneTimeLimitSeconds(int isochroneTimeLimitSeconds) {
        this.isochroneTimeLimitSeconds = isochroneTimeLimitSeconds;
    }

    @Bean
    @Qualifier("isochroneIntervalSeconds")
    public int getIsochroneIntervalSeconds() {
        LOG.info("Using isochroneIntervalSeconds: {}", isochroneIntervalSeconds);
        return isochroneIntervalSeconds;
    }

    public void setIsochroneIntervalSeconds(int isochroneIntervalSeconds) {
        this.isochroneIntervalSeconds = isochroneIntervalSeconds;
    }

    @Bean
    @Qualifier("overrideIsochroneProfile")
    public IsochroneProfile getOverrideIsochroneProfile() {
        LOG.info("Using overrideIsochroneProfile: {}", overrideIsochroneProfile);
        return overrideIsochroneProfile;
    }

    public void setOverrideIsochroneProfile(IsochroneProfile overrideIsochroneProfile) {
        this.overrideIsochroneProfile = overrideIsochroneProfile;
    }

    @Bean
    @Qualifier("overrideReversedIsochrone")
    public Boolean getOverrideReversedIsochrone() {
        LOG.info("Using overrideReversedIsochrone: {}", overrideReversedIsochrone);
        return overrideReversedIsochrone;
    }

    public void setOverrideReversedIsochrone(Boolean overrideReversedIsochrone) {
        this.overrideReversedIsochrone = overrideReversedIsochrone;
    }

    @Bean
    @Qualifier("enabledIsochroneProfiles")
    public ArrayList<IsochroneProfile> enabledIsochroneProfiles(@Value("${isochroneAPI.enabledIsochroneProfiles}")
                                                                  String enabledIsochroneProfiles) {
        ArrayList<IsochroneProfile> profiles = new ArrayList<>();
        if (StringUtils.isNotBlank(enabledIsochroneProfiles)) {
            Arrays.stream(enabledIsochroneProfiles.split(",")).forEach(it ->
                    profiles.add(IsochroneProfile.fromString(it.trim()))
            );
        } else {
            throw new RuntimeException("isochroneAPI.enabledIsochroneProfiles must be specified!");
        }
        return profiles;
    }
}
