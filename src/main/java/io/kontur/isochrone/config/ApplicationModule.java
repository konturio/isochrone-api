package io.kontur.isochrone.config;

import com.google.inject.Binder;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import io.bootique.BQCoreModule;
import io.bootique.ConfigModule;
import io.bootique.command.CommandDecorator;
import io.bootique.config.ConfigurationFactory;
import io.bootique.jetty.command.ServerCommand;
import io.kontur.isochrone.command.CalculationRestartCommand;

/**
 * Contains bindings for production dependencies.
 *
 * @author Oleg Kurbatov &lt;okurbatov@objectstyle.com&gt;
 */
public class ApplicationModule extends ConfigModule {

    @Override
    protected String defaultConfigPrefix() {
        return "isochroneAPI";
    }

    @Override
    public void configure(Binder binder) {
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
                .setDefaultCommand(ServerCommand.class)
                .decorateCommand(ServerCommand.class, commandDecorator);
    }


    @Provides
    @Singleton
    public IsochroneApiSettingsFactory createTrafficCamsSettings(ConfigurationFactory configFactory) {
        return configFactory.config(IsochroneApiSettingsFactory.class, configPrefix);
    }

}
