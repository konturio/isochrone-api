package io.kontur.isochrone;

import io.kontur.isochrone.settings.IsochroneApiSettingsFactory;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * This class prepares and launches the application.
 */
@SpringBootApplication(scanBasePackages = "io.kontur.isochrone")
@MapperScan(basePackages = "io.kontur.isochrone.domain.mapper")
@EnableConfigurationProperties({IsochroneApiSettingsFactory.class})
public class IsochroneCalculationApp {

    public static void main(String[] args) {
        SpringApplication.run(IsochroneCalculationApp.class);
    }

    @Bean
    ExecutorService executorService() {
        return Executors.newWorkStealingPool();
    }
}
