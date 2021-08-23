package io.kontur.isochrone.config;

import io.kontur.isochrone.config.settings.IsochroneApiSettingsFactory;
import io.kontur.isochrone.dao.IsochroneDAO;
import io.kontur.isochrone.rest.IsochroneController;
import io.kontur.isochrone.rest.PointsController;
import io.kontur.isochrone.service.IsochroneCalculationService;
import io.swagger.v3.jaxrs2.integration.resources.AcceptHeaderOpenApiResource;
import io.swagger.v3.jaxrs2.integration.resources.OpenApiResource;
import org.glassfish.jersey.server.ResourceConfig;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Configuration
public class ResourcesConfig extends ResourceConfig {

    @Bean
    OpenApiResource openApiResource() {
        OpenApiResource openApiResource = new OpenApiResource();
        register(openApiResource);
        return openApiResource;
    }

    @Bean
    ExecutorService executorService() {
        return Executors.newWorkStealingPool();
    }

    @Bean
    IsochroneController isochroneController(IsochroneDAO dao, ExecutorService executor,
                                            IsochroneCalculationService calculationService,
                                            IsochroneApiSettingsFactory settingsFactory) {
        IsochroneController isochroneController = new IsochroneController(dao, executor, calculationService, settingsFactory);
        register(isochroneController);
        return isochroneController;
    }

    @Bean
    PointsController pointsController(IsochroneCalculationService calculationService,
                                      ExecutorService executor) {
        PointsController pointsController = new PointsController(calculationService, executor);
        register(pointsController);
        return pointsController;
    }

}
