package io.kontur.isochrone.config;

import com.google.inject.Binder;
import com.google.inject.Singleton;
import com.google.inject.TypeLiteral;
import io.bootique.ConfigModule;
import io.kontur.isochrone.domain.Isochrone;
import io.kontur.isochrone.processor.IsochroneCalculationProcessor;
import io.kontur.isochrone.service.IsochroneCalculationService;
import io.kontur.isochrone.service.IsochroneCalculationServiceImpl;
import reactor.core.publisher.FluxSink;

public class IsochroneCalculationModule extends ConfigModule {

    @Override
    public void configure(Binder binder) {
        binder.bind(new TypeLiteral<FluxSink<Isochrone>>() {})
                .toProvider(IsochroneCalculationProcessor.class).in(Singleton.class);
        binder.bind(IsochroneCalculationService.class).to(IsochroneCalculationServiceImpl.class).in(Singleton.class);
    }
}
