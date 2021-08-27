package io.kontur.isochrone.config;

import io.kontur.isochrone.rest.IsochroneController;
import io.kontur.isochrone.rest.PointsController;
import io.swagger.v3.jaxrs2.integration.resources.OpenApiResource;
import org.glassfish.jersey.server.ResourceConfig;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ResourcesConfig extends ResourceConfig {

    public ResourcesConfig() {
        register(IsochroneController.class);
        register(PointsController.class);
        register(OpenApiResource.class);
    }
}
