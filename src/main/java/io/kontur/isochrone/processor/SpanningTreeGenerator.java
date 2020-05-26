package io.kontur.isochrone.processor;

import io.kontur.isochrone.domain.Isochrone;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.MultiPoint;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.io.ParseException;
import org.locationtech.jts.io.WKTReader;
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

    public Mono<? extends Isochrone> generateSpanningTree(Isochrone isochrone, Scheduler calculationScheduler) {
        return Mono.just(isochrone)
                .flatMapIterable(this::splitIsochronePointsIntoGeometries)
                .parallel()
                .runOn(calculationScheduler)
                .doOnNext(geometry -> generateTree(isochrone, geometry))
                .sequential()
                .last()
                .map(geometry -> isochrone)
                .doOnError(e -> LOG.error(e.getMessage(), e))
                .onErrorResume(e -> Mono.empty());
    }

    private Collection<Point> splitIsochronePointsIntoGeometries(Isochrone isochrone) {
        try {
            Geometry points = wktReader.read(isochrone.getPoints());

            if (points instanceof MultiPoint) {
                List<Point> result = new ArrayList<>();
                for (int i = 0; i < points.getNumGeometries(); i++) {
                    result.add((Point) points.getGeometryN(i));
                }
                return result;
            } else if (points instanceof Point) {
                return Collections.singletonList((Point) points);
            } else {
                throw new RuntimeException("Only Point and MultiPoint geometries are supported. Got: " +
                        points.getClass().getSimpleName());
            }
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
    }

    abstract protected void generateTree(Isochrone isochrone, Point geometry);
}
