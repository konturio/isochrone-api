package io.kontur.isochrone.processor;

import io.kontur.isochrone.domain.Isochrone;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryCollection;
import org.locationtech.jts.io.ParseException;
import org.locationtech.jts.io.WKTReader;
import org.reactivestreams.Publisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Scheduler;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public abstract class SpanningTreeGenerator {

    private static final Logger LOG = LoggerFactory.getLogger(SpanningTreeGenerator.class);
    private final WKTReader wktReader = new WKTReader();

    public Publisher<? extends Isochrone> generateSpanningTree(Isochrone isochrone, Scheduler calculationScheduler) {
        return Mono.just(isochrone)
                .flatMapIterable(this::splitIsochronePointsIntoGeometries)
                .parallel()
                .runOn(calculationScheduler)
                .doOnNext(this::generateTree)
                .sequential()
                .last()
                .map(geometry -> isochrone)
                .doOnError(e -> LOG.error(e.getMessage(), e))
                .onErrorResume(e -> Mono.empty());
    }

    private Collection<Geometry> splitIsochronePointsIntoGeometries(Isochrone isochrone) {
        try {
            Geometry points = wktReader.read(isochrone.getPoints());

            if (points instanceof GeometryCollection) {
                List<Geometry> result = new ArrayList<>();
                for (int i = 0; i < points.getNumGeometries(); i++) {
                    result.add(points.getGeometryN(i));
                }
                return result;
            } else {
                return Collections.singletonList(points);
            }
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
    }

    abstract protected void generateTree(Geometry geometry);
}
