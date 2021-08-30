package io.kontur.isochrone.startup;

import io.kontur.isochrone.dao.IsochroneDAO;
import io.kontur.isochrone.domain.Isochrone;
import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;
import reactor.core.publisher.FluxSink;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.concurrent.ExecutorService;
import java.util.function.Function;

@Component
public class CalculateIsochronesOnStartup {
    private static final Logger LOG = LoggerFactory.getLogger(CalculateIsochronesOnStartup.class);
    private final ExecutorService executorService;
    private final IsochroneDAO isochroneDAO;
    private final FluxSink<Isochrone> calculationSink;

    public CalculateIsochronesOnStartup(ExecutorService executorService, IsochroneDAO isochroneDAO, FluxSink<Isochrone> calculationSink) {
        this.executorService = executorService;
        this.isochroneDAO = isochroneDAO;
        this.calculationSink = calculationSink;
    }

    @Bean
    CommandLineRunner recalculateOnStartup() {
        return (strs) ->
            executorService.submit(() -> {
                try {
                    Mono.fromCallable(isochroneDAO::getNotCalculated)
                        .filter(CollectionUtils::isNotEmpty)
                        .doOnNext(isochrones -> LOG
                            .info("Restarting calculation process. The number of isochrones to calculate: {}",
                                isochrones.size()))
                        .flatMapIterable(Function.identity())
                        .doOnNext(calculationSink::next)
                        .doOnError(throwable -> LOG.error(throwable.getMessage(), throwable))
                        .subscribeOn(Schedulers.elastic())
                        .subscribe();
                } catch (Exception e) {
                    LOG.error(e.getMessage(), e);
                }
                LOG.info("Recalculation initiated!");
            });
    }
}
