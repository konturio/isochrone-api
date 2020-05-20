package io.kontur.isochrone.processor;

import io.kontur.isochrone.config.IsochroneApiSettingsFactory;
import io.kontur.isochrone.dao.IsochroneDAO;
import io.kontur.isochrone.domain.Isochrone;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import reactor.core.publisher.Flux;
import reactor.core.publisher.FluxSink;
import reactor.core.publisher.UnicastProcessor;
import reactor.core.scheduler.Scheduler;
import reactor.core.scheduler.Schedulers;
import reactor.util.function.Tuples;

import javax.inject.Inject;
import javax.inject.Provider;
import java.util.Map;

/**
 * Calculates isochrones.
 * <br/>
 * Initializes calculation {@link UnicastProcessor} and provides a {@link FluxSink}
 */
public class IsochroneCalculationProcessor implements Provider<FluxSink<Isochrone>> {

    private static final Logger LOG = LoggerFactory.getLogger(IsochroneCalculationProcessor.class);
    private static final UnicastProcessor<Isochrone> CALCULATION_PROCESSOR = UnicastProcessor.create();

    private static FluxSink<Isochrone> calculationSink = null;

    private final IsochroneDAO isochroneDAO;
    private final Map<String, SpanningTreeGenerator> treeGenerators;
    private final Scheduler calculationScheduler;

    @Inject
    public IsochroneCalculationProcessor(IsochroneDAO isochroneDAO,
                                         IsochroneApiSettingsFactory config,
                                         Map<String, SpanningTreeGenerator> treeGenerators) {
        this.isochroneDAO = isochroneDAO;
        this.treeGenerators = treeGenerators;

        calculationScheduler = Schedulers.newParallel("isochrone-calc", config.getCalculationWorkersNumber());
    }

    @Override
    public FluxSink<Isochrone> get() {
        if (calculationSink == null) {
            synchronized (this) {
                if (calculationSink == null) {
                    init();
                    calculationSink = CALCULATION_PROCESSOR.sink(FluxSink.OverflowStrategy.BUFFER);
                }
            }
        }

        return calculationSink;
    }

    private void init() {
        CALCULATION_PROCESSOR
                .publishOn(Schedulers.elastic())
                .map(isochrone -> Tuples.of(isochrone, chooseTreeGenerator(isochrone)))
                .flatMap(tuple -> tuple.getT2().generateSpanningTree(tuple.getT1(), calculationScheduler))
                .parallel()
                .runOn(calculationScheduler)
                .doOnNext(isochroneDAO::calculateIsochrone)
                .sequential()
                .doOnError(e -> LOG.error(e.getMessage(), e))
                .onErrorResume(e -> Flux.empty())
                .subscribe();
    }

    private SpanningTreeGenerator chooseTreeGenerator(Isochrone isochrone) {
        return treeGenerators.getOrDefault(isochrone.getCalculationMode(),
                treeGenerators.get(WalkingTimeSpanningTreeGenerator.MODE_NAME));
    }

}
