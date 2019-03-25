package io.kontur.isochrone.config;

import com.google.inject.Binder;
import io.bootique.BQCoreModule;
import io.bootique.ConfigModule;
import io.bootique.command.CommandDecorator;
import io.bootique.jetty.command.ServerCommand;
import io.bootique.liquibase.command.UpdateCommand;

/**
 * Contains bindings for production dependencies.
 *
 * @author Oleg Kurbatov &lt;okurbatov@objectstyle.com&gt;
 */
public class ApplicationModule extends ConfigModule {

    @Override
    public void configure(Binder binder) {
        CommandDecorator extraCommands = CommandDecorator.builder()
                .beforeRun(UpdateCommand.class)
                .build();
        BQCoreModule.extend(binder)
                .addConfig("classpath:config.yaml")
                .declareVar("jdbc.database.jdbcUrl", "DB_URL")
                .declareVar("jdbc.database.username", "DB_USER")
                .declareVar("jdbc.database.password", "DB_PASSWORD")
                .declareVar("jwt.jwksUrl", "JWKS_URL")
                .setDefaultCommand(ServerCommand.class);
    }
    
}
