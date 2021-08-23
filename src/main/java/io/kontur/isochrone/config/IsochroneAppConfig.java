package io.kontur.isochrone.config;

import io.kontur.isochrone.config.settings.IsochroneApiSettingsFactory;
import io.kontur.isochrone.dao.IsochroneDAO;
import io.kontur.isochrone.dao.UserPointDAO;
import io.kontur.isochrone.domain.Isochrone;
import io.kontur.isochrone.domain.typehandler.UUIDArrayTypeHandler;
import io.kontur.isochrone.domain.typehandler.UUIDTypeHandler;
import io.kontur.isochrone.processor.IsochroneCalculationProcessor;
import io.kontur.isochrone.service.IsochroneCalculationService;
import io.kontur.isochrone.service.IsochroneCalculationServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.core.publisher.FluxSink;

import javax.inject.Singleton;

@Configuration
public class IsochroneAppConfig {

    @Bean
    @Singleton
    IsochroneCalculationProcessor isochroneCalculationProcessor(IsochroneDAO isochroneDAO,
                                                                UserPointDAO userPointDAO,
                                                                IsochroneApiSettingsFactory settingsFactory) {
        return new IsochroneCalculationProcessor(userPointDAO, isochroneDAO, settingsFactory);
    }

    @Bean
    @Singleton
    IsochroneCalculationService provideIsochroneCalculationService(IsochroneDAO isochroneDAO,
                                                                   UserPointDAO userPointDAO,
                                                                   IsochroneApiSettingsFactory settingsFactory,
                                                                   FluxSink<Isochrone> calculationProcessor) {
        return new IsochroneCalculationServiceImpl(userPointDAO, isochroneDAO, settingsFactory.getPopulationApi(),
            calculationProcessor);
    }

    @Bean
    @Singleton
    FluxSink<Isochrone> fluxSink(IsochroneCalculationProcessor isochroneCalculationProcessor) {
        return isochroneCalculationProcessor.get(); //todo check
    }

    @Bean
    UUIDArrayTypeHandler uuidArrayTypeHandler() {
        return new UUIDArrayTypeHandler();
    }

    @Bean
    UUIDTypeHandler uuidTypeHandler() {
        return new UUIDTypeHandler();
    }
}
