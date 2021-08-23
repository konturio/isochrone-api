package io.kontur.isochrone.config;

import io.kontur.isochrone.dao.IsochroneDAO;
import io.kontur.isochrone.domain.Isochrone;
import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import reactor.core.publisher.FluxSink;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import javax.annotation.PostConstruct;
import java.util.concurrent.ExecutorService;
import java.util.function.Function;

@Configuration
public class CalculationRestartConfig {

    private Logger LOG = LoggerFactory.getLogger(CalculationRestartConfig.class);

    @Autowired
    ExecutorService executorService;
    @Autowired
    IsochroneDAO isochroneDAO;
    @Autowired
    FluxSink<Isochrone> calculationProcessor;

    @PostConstruct
    void recalculateOnStartup() {
        executorService.submit(() -> {
            try {
                Mono.fromCallable(isochroneDAO::getNotCalculated)
                    .filter(CollectionUtils::isNotEmpty)
                    .doOnNext(isochrones -> LOG
                        .info("Restarting calculation process. The number of isochrones to calculate: {}",
                            isochrones.size()))
                    .flatMapIterable(Function.identity())
                    .doOnNext(calculationProcessor::next)
                    .doOnError(throwable -> LOG.error(throwable.getMessage(), throwable))
                    .subscribeOn(Schedulers.elastic())
                    .subscribe();
            } catch (Exception e) {
                LOG.error(e.getMessage(), e);
            }
            LOG.info("Recalculation succeeded");
        });
    }
}
