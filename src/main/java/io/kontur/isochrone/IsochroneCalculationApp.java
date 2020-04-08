package io.kontur.isochrone;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.jaxrs.base.JsonMappingExceptionMapper;
import com.fasterxml.jackson.jaxrs.base.JsonParseExceptionMapper;
import com.fasterxml.jackson.jaxrs.json.JacksonJaxbJsonProvider;
import io.bootique.BQCoreModule;
import io.bootique.Bootique;
import io.bootique.ConfigModule;
import io.bootique.command.CommandDecorator;
import io.bootique.config.ConfigurationFactory;
import io.bootique.di.Binder;
import io.bootique.di.Key;
import io.bootique.di.Provides;
import io.bootique.di.TypeLiteral;
import io.bootique.jersey.JerseyModule;
import io.bootique.jetty.command.ServerCommand;
import io.bootique.mybatis.MybatisModule;
import io.kontur.isochrone.command.CalculationRestartCommand;
import io.kontur.isochrone.config.IsochroneApiSettingsFactory;
import io.kontur.isochrone.dao.IsochroneDAO;
import io.kontur.isochrone.dao.UserPointDAO;
import io.kontur.isochrone.domain.Isochrone;
import io.kontur.isochrone.domain.mapper.IsochroneMapper;
import io.kontur.isochrone.domain.mapper.UserPointMapper;
import io.kontur.isochrone.domain.typehandler.UUIDArrayTypeHandler;
import io.kontur.isochrone.domain.typehandler.UUIDTypeHandler;
import io.kontur.isochrone.processor.IsochroneCalculationProcessor;
import io.kontur.isochrone.rest.IsochroneController;
import io.kontur.isochrone.rest.PointsController;
import io.kontur.isochrone.rest.RootController;
import io.kontur.isochrone.service.IsochroneCalculationService;
import io.kontur.isochrone.service.IsochroneCalculationServiceImpl;
import org.apache.ibatis.session.SqlSessionManager;
import reactor.core.publisher.FluxSink;

import javax.inject.Singleton;
import javax.ws.rs.ext.MessageBodyReader;
import javax.ws.rs.ext.MessageBodyWriter;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * This class prepares and launches the application.
 */
public class IsochroneCalculationApp extends ConfigModule {

    public static void main(String[] args) {
        Bootique.app(args)
                .autoLoadModules()
                .exec()
                .exit();
    }

    @Override
    protected String defaultConfigPrefix() {
        return "isochroneAPI";
    }

    @Override
    public void configure(Binder binder) {
        binder.bind(ExecutorService.class).toInstance(Executors.newWorkStealingPool());
        binder.bind(Key.get(new TypeLiteral<FluxSink<Isochrone>>() {
        }))
                .toProvider(IsochroneCalculationProcessor.class).inSingletonScope();

        CommandDecorator commandDecorator = CommandDecorator.builder().alsoRun(CalculationRestartCommand.class).build();

        BQCoreModule.extend(binder)
                .addConfig("classpath:config.yaml")
                .declareVar("jdbc.database.jdbcUrl", "DB_URL")
                .declareVar("jdbc.database.username", "DB_USER")
                .declareVar("jdbc.database.password", "DB_PASSWORD")
                .declareVar("jdbc.database.maximumPoolSize", "DB_MAX_POOL_SIZE")
                .declareVar("isochroneAPI.populationAPI", "POPULATION_API")
                .declareVar("isochroneAPI.calculationWorkersNumber", "CALCULATION_WORKERS_NUMBER")
                .declareVar("isochroneAPI.isochroneTimeLimitSeconds", "ISOCHRONE_TIME_LIMIT_SECONDS")
                .declareVar("isochroneAPI.isochroneIntervalSeconds", "ISOCHRONE_INTERVAL_SECONDS")
                .addCommand(CalculationRestartCommand.class)
                .decorateCommand(ServerCommand.class, commandDecorator);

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
                .addResource(PointsController.class);

        MybatisModule.extend(binder)
                .addMapper(IsochroneMapper.class)
                .addMapper(UserPointMapper.class)
                .addTypeHandler(UUIDArrayTypeHandler.class)
                .addTypeHandler(UUIDTypeHandler.class);
    }

    @Provides
    @Singleton
    public IsochroneApiSettingsFactory createTrafficCamsSettings(ConfigurationFactory configFactory) {
        return configFactory.config(IsochroneApiSettingsFactory.class, configPrefix);
    }

    @Provides
    @Singleton
    public IsochroneDAO provideIsochroneDAO(SqlSessionManager sessionManager,
                                            IsochroneApiSettingsFactory settingsFactory) {
        return new IsochroneDAO(sessionManager, settingsFactory.getIsochroneTimeLimitSeconds(),
                settingsFactory.getIsochroneIntervalSeconds());
    }

    @Provides
    @Singleton
    public UserPointDAO provideUserPointDAO(SqlSessionManager sessionManager,
                                            IsochroneApiSettingsFactory settingsFactory) {
        return new UserPointDAO(sessionManager, settingsFactory.getIsochroneTimeLimitSeconds());
    }

    @Provides
    @Singleton
    public IsochroneCalculationService provideIsochroneCalculationService(IsochroneDAO isochroneDAO,
                                                                          UserPointDAO userPointDAO,
                                                                          IsochroneApiSettingsFactory settingsFactory,
                                                                          FluxSink<Isochrone> calculationProcessor) {
        return new IsochroneCalculationServiceImpl(userPointDAO, isochroneDAO, settingsFactory.getPopulationAPI(),
                calculationProcessor);
    }

}
