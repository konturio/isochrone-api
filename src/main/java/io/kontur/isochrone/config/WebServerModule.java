package io.kontur.isochrone.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.jaxrs.base.JsonMappingExceptionMapper;
import com.fasterxml.jackson.jaxrs.base.JsonParseExceptionMapper;
import com.fasterxml.jackson.jaxrs.json.JacksonJaxbJsonProvider;
import com.google.inject.Binder;
import com.google.inject.Singleton;
import io.bootique.ConfigModule;
import io.bootique.jersey.JerseyModule;
import io.kontur.isochrone.rest.IsochroneController;
import io.kontur.isochrone.rest.RootController;
import io.kontur.isochrone.rest.PointsController;
import io.kontur.isochrone.service.IsochroneCalculationService;
import io.kontur.isochrone.service.IsochroneCalculationServiceImpl;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.ws.rs.ext.MessageBodyReader;
import javax.ws.rs.ext.MessageBodyWriter;

/**
 * Provides configuration for a http server.
 *
 * @author Oleg Kurbatov &lt;okurbatov@objectstyle.com&gt;
 */
public class WebServerModule extends ConfigModule {
    
    @Override
    public void configure(Binder binder) {
        binder.bind(ExecutorService.class)
                .toInstance(Executors.newWorkStealingPool());
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        JerseyModule.extend(binder)
                .addFeature(context -> context.register(JsonParseExceptionMapper.class)
                    .register(JsonMappingExceptionMapper.class)
                    .register(
                        new JacksonJaxbJsonProvider(mapper, JacksonJaxbJsonProvider.DEFAULT_ANNOTATIONS),
                        MessageBodyReader.class,
                        MessageBodyWriter.class
                    ) != null)
                .addResource(RootController.class)
                .addResource(IsochroneController.class)
                .addResource(PointsController.class)
                ;

        binder.bind(IsochroneCalculationService.class).to(IsochroneCalculationServiceImpl.class).in(Singleton.class);
    }
    
}
