package io.kontur.isochrone;

import io.kontur.isochrone.config.settings.IsochroneApiSettingsFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.ComponentScan;

/**
 * This class prepares and launches the application.
 */
@SpringBootApplication
@ComponentScan(basePackages = "io.kontur.isochrone.config")
@EnableConfigurationProperties({IsochroneApiSettingsFactory.class})
public class IsochroneCalculationApp {

    public static void main(String[] args) {
        SpringApplication.run(IsochroneCalculationApp.class);
    }

}
