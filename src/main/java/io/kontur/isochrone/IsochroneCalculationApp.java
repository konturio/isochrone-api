package io.kontur.isochrone;

import com.jayway.jsonpath.Configuration;
import com.jayway.jsonpath.Option;
import com.jayway.jsonpath.spi.json.JacksonJsonProvider;
import com.jayway.jsonpath.spi.json.JsonProvider;
import com.jayway.jsonpath.spi.mapper.JacksonMappingProvider;
import com.jayway.jsonpath.spi.mapper.MappingProvider;
import io.bootique.BQCoreModule;
import io.bootique.Bootique;
import io.bootique.command.CommandDecorator;
import io.bootique.config.ConfigurationFactory;
import io.bootique.di.*;
import io.bootique.jersey.JerseyModule;
import io.bootique.jersey.client.HttpTargets;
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
import io.kontur.isochrone.processor.CarDistanceSpanningTreeGenerator;
import io.kontur.isochrone.processor.IsochroneCalculationProcessor;
import io.kontur.isochrone.processor.SpanningTreeGenerator;
import io.kontur.isochrone.processor.WalkingTimeSpanningTreeGenerator;
import io.kontur.isochrone.rest.IsochroneController;
import io.kontur.isochrone.rest.PointsController;
import io.kontur.isochrone.service.IsochroneCalculationService;
import io.kontur.isochrone.service.IsochroneCalculationServiceImpl;
import io.kontur.isochrone.service.RoutingService;
import org.apache.ibatis.session.SqlSessionManager;
import reactor.core.publisher.FluxSink;

import javax.inject.Singleton;
import java.util.EnumSet;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * This class prepares and launches the application.
 */
public class IsochroneCalculationApp implements BQModule {

    public static void main(String[] args) {
        Bootique.app(args)
                .autoLoadModules()
                .exec()
                .exit();
    }

    @Override
    public void configure(Binder binder) {
        binder.bind(ExecutorService.class).toInstance(Executors.newWorkStealingPool());
        binder.bind(Key.get(new TypeLiteral<FluxSink<Isochrone>>() {}))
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

        JerseyModule.extend(binder)
                .addResource(IsochroneController.class)
                .addResource(PointsController.class);

        MybatisModule.extend(binder)
                .addMapper(IsochroneMapper.class)
                .addMapper(UserPointMapper.class)
                .addTypeHandler(UUIDArrayTypeHandler.class)
                .addTypeHandler(UUIDTypeHandler.class);

        defineSpanningTreeGenerators(binder);
        initJsonPathConfiguration();
    }

    @Provides
    @Singleton
    public IsochroneApiSettingsFactory createSettingsFactory(ConfigurationFactory configFactory) {
        return configFactory.config(IsochroneApiSettingsFactory.class, "isochroneAPI");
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

    @Provides
    @Singleton
    public RoutingService provideRoutingService(IsochroneApiSettingsFactory isochroneApiSettingsFactory, HttpTargets targets) {
        return isochroneApiSettingsFactory.createRoutingService(targets);
    }

    private void initJsonPathConfiguration() {
        Configuration.setDefaults(new Configuration.Defaults() {

            private final JsonProvider jsonProvider = new JacksonJsonProvider();
            private final MappingProvider mappingProvider = new JacksonMappingProvider();

            @Override
            public JsonProvider jsonProvider() {
                return jsonProvider;
            }

            @Override
            public MappingProvider mappingProvider() {
                return mappingProvider;
            }

            @Override
            public Set<Option> options() {
                return EnumSet.noneOf(Option.class);
            }
        });
    }

    private void defineSpanningTreeGenerators(Binder binder) {
        MapBuilder<String, SpanningTreeGenerator> locationMap = binder.bindMap(String.class, SpanningTreeGenerator.class);
        locationMap.put(WalkingTimeSpanningTreeGenerator.MODE_NAME, WalkingTimeSpanningTreeGenerator.class);
        locationMap.put(CarDistanceSpanningTreeGenerator.MODE_NAME, CarDistanceSpanningTreeGenerator.class);
    }

}
