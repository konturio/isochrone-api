package io.kontur.isochrone.processor;

import io.kontur.isochrone.dao.IsochroneDAO;
import io.kontur.isochrone.dao.UserPointDAO;
import io.kontur.isochrone.domain.Isochrone;
import org.apache.commons.collections.CollectionUtils;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryCollection;
import org.locationtech.jts.io.ParseException;
import org.locationtech.jts.io.WKTReader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.FluxSink;
import reactor.core.publisher.Mono;
import reactor.core.publisher.UnicastProcessor;
import reactor.core.scheduler.Scheduler;
import reactor.core.scheduler.Schedulers;
import reactor.util.function.Tuple2;
import reactor.util.function.Tuples;

import javax.inject.Provider;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Calculates isochrones.
 * <br/>
 * Initializes calculation {@link UnicastProcessor} and provides a {@link FluxSink}
 */
@Component
public class IsochroneCalculationProcessor implements Provider<FluxSink<Isochrone>> {

    private static final Logger LOG = LoggerFactory.getLogger(IsochroneCalculationProcessor.class);
    private static final UnicastProcessor<Isochrone> CALCULATION_PROCESSOR = UnicastProcessor.create();

    private static FluxSink<Isochrone> calculationSink = null;

    private final WKTReader wktReader = new WKTReader();
    private final UserPointDAO userPointDAO;
    private final IsochroneDAO isochroneDAO;
    private final int calculationWorkersNumber;

    public IsochroneCalculationProcessor(UserPointDAO userPointDAO, IsochroneDAO isochroneDAO,
                                         @Qualifier("calculationWorkersNumber") int calculationWorkersNumber) {
        this.userPointDAO = userPointDAO;
        this.isochroneDAO = isochroneDAO;
        this.calculationWorkersNumber = calculationWorkersNumber;
    }

    private void init() {
        Scheduler isochroneCalculationScheduler = Schedulers
            .newParallel("isochrone-calc", calculationWorkersNumber);

        CALCULATION_PROCESSOR
            .publishOn(Schedulers.elastic())
            .map(ischrn -> {
                try {
                    Geometry points = wktReader.read(ischrn.getPoints());
                    if (points instanceof GeometryCollection) {
                        Tuple2<Isochrone, List<Geometry>> result = Tuples.of(ischrn, new ArrayList<>());
                        for (int i = 0; i < points.getNumGeometries(); i++) {
                            result.getT2().add(points.getGeometryN(i));
                        }
                        return result;
                    } else {
                        return Tuples.of(ischrn, Collections.singletonList(points));
                    }
                } catch (ParseException e) {
                    LOG.error(e.getMessage(), e);
                    return Tuples.of(ischrn, Collections.emptyList());
                }
            })
            .flatMap(t -> {
                if (CollectionUtils.isNotEmpty(t.getT2())) {
                    return Mono.justOrEmpty(
                        Mono.just(t)
                            .flatMapIterable(Tuple2::getT2)
                            .cast(Geometry.class)
                            .parallel()
                            .runOn(isochroneCalculationScheduler)
                            .doOnNext(o -> userPointDAO.generateSpanningTree(o.toText(), t.getT1().getIsochroneProfile(),
                                t.getT1().isReversed()))
                            .sequential()
                            .last()
                            .map(geometry -> t.getT1())
                            .doOnError(e -> LOG.error(e.getMessage(), e))
                            .onErrorResume(e -> Mono.empty())
                            .block()); //wait until generateSpanningTree completes for all user points
                } else {
                    return Mono.just(t.getT1());
                }
            })
            .parallel()
            .runOn(isochroneCalculationScheduler)
            .doOnNext(isochroneDAO::calculateIsochrone)
            .sequential()
            .doOnError(e -> LOG.error(e.getMessage(), e))
            .onErrorResume(e -> Flux.empty())
            .subscribe();
    }

    @Bean
    @Override
    public FluxSink<Isochrone> get() { //todo it starts even before the liquibase applies the patch!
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
}
