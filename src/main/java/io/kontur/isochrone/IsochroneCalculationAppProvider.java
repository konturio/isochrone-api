package io.kontur.isochrone;

import io.bootique.BQModuleProvider;
import io.bootique.di.BQModule;
import io.kontur.isochrone.config.IsochroneApiSettingsFactory;

import java.lang.reflect.Type;
import java.util.Collections;
import java.util.Map;

public class IsochroneCalculationAppProvider implements BQModuleProvider {

    @Override
    public BQModule module() {
        return new IsochroneCalculationApp();
    }

    public Map<String, Type> configs() {
        return Collections.singletonMap("isochroneAPI", IsochroneApiSettingsFactory.class);
    }
}
