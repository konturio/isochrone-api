package io.kontur.isochrone.config;

import com.google.inject.Binder;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import io.bootique.BQCoreModule;
import io.bootique.ConfigModule;
import io.bootique.config.ConfigurationFactory;
import io.bootique.jetty.command.ServerCommand;

/**
 * Contains bindings for production dependencies.
 *
 * @author Oleg Kurbatov &lt;okurbatov@objectstyle.com&gt;
 */
public class ApplicationModule extends ConfigModule {

    @Override
    protected String defaultConfigPrefix() {
        return "isochrone-api";
    }

    @Override
    public void configure(Binder binder) {
        BQCoreModule.extend(binder)
                .addConfig("classpath:config.yaml")
                .declareVar("jdbc.database.jdbcUrl", "DB_URL")
                .declareVar("jdbc.database.username", "DB_USER")
                .declareVar("jdbc.database.password", "DB_PASSWORD")
                .declareVar("jwt.jwksUrl", "JWKS_URL")
                .declareVar("isochrone-api.populationAPI", "POPULATION_API")
                .setDefaultCommand(ServerCommand.class);
    }


    @Provides
    @Singleton
    public IsochroneApiSettingsFactory createTrafficCamsSettings(ConfigurationFactory configFactory) {
        return configFactory.config(IsochroneApiSettingsFactory.class, configPrefix);
    }

}
