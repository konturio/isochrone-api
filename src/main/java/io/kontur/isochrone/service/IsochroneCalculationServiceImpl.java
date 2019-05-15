package io.kontur.isochrone.service;

import com.google.gson.Gson;
import com.google.inject.Inject;
import io.kontur.isochrone.config.IsochroneApiSettingsFactory;
import io.kontur.isochrone.dao.IsochroneDAO;
import io.kontur.isochrone.dao.UserPointDAO;
import io.kontur.isochrone.domain.Isochrone;
import io.kontur.isochrone.dto.IsochroneDTO;
import io.kontur.isochrone.dto.IsochroneVoronoiDTO;
import io.kontur.isochrone.dto.PopulationApiDTO;
import io.kontur.isochrone.rest.PointsController;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryCollection;
import org.locationtech.jts.io.ParseException;
import org.locationtech.jts.io.WKTReader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import reactor.netty.ByteBufFlux;
import reactor.netty.http.client.HttpClient;
import reactor.util.function.Tuple2;
import reactor.util.function.Tuples;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collector;

public class IsochroneCalculationServiceImpl implements IsochroneCalculationService {

    private static final Logger LOG = LoggerFactory.getLogger(PointsController.class);
    private static final WKTReader wktReader = new WKTReader();

    private final UserPointDAO userPointDAO;
    private final IsochroneDAO isochroneDAO;
    private final IsochroneApiSettingsFactory settingsFactory;
    private final Gson gson = new Gson();
    private final Collector<Tuple2<IsochroneVoronoiDTO, PopulationApiDTO>,
            Map<String, Map<String, Integer>>,
            Map<String, Map<String, Integer>>> populationResultCollector = Collector.of(
                    HashMap::new,
                    (map, tuple) -> {
                        map.computeIfAbsent(tuple.getT1().getPointCoord(), s -> new HashMap<>());
                        map.get(tuple.getT1().getPointCoord()).put(
                                String.valueOf(tuple.getT1().getMin()), tuple.getT2().getPopulation());
                    },
                    (l, r) -> {
                        r.forEach((key, value) -> {
                            l.merge(key, value, (population1, population2) -> {
                                population1.putAll(population2);
                                return population1;
                            });
                        });
                        return l;
                    },
                    Collector.Characteristics.UNORDERED);

    @Inject
    public IsochroneCalculationServiceImpl(UserPointDAO userPointDAO, IsochroneDAO isochroneDAO,
                                           IsochroneApiSettingsFactory settingsFactory) {
        this.userPointDAO = userPointDAO;
        this.isochroneDAO = isochroneDAO;
        this.settingsFactory = settingsFactory;
    }

    public Isochrone obtainIsochrone(IsochroneDTO isochroneDTO) {
        if (isochroneDTO.getId() != null) {
            Optional<Isochrone> existingIsochrone = isochroneDAO.getById(isochroneDTO.getId());
            if (existingIsochrone.isPresent()) {
                return existingIsochrone.get();
            }
        }
        Optional<Isochrone> existingIsochrone = isochroneDAO
                .getByGeometries(isochroneDTO.getPoints(), isochroneDTO.getShape());
        if (existingIsochrone.isPresent()) {
            return existingIsochrone.get();
        }

        Isochrone isochrone = isochroneDAO.create(isochroneDTO);
        calculate(isochrone);
        return isochrone;
    }

    private void calculate(Isochrone isochrone) {
        Mono.just(isochrone)
                .filter(Isochrone::isNew)
                .flatMapIterable(ischrn -> {
                    try {
                        Geometry points = wktReader.read(ischrn.getPoints());
                        if (points instanceof GeometryCollection) {
                            List<Tuple2<Isochrone, Geometry>> result = new ArrayList<>();
                            for (int i = 0; i < points.getNumGeometries(); i++) {
                                result.add(Tuples.of(ischrn, points.getGeometryN(i)));
                            }
                            return result;
                        } else {
                            return Collections.singletonList(Tuples.of(ischrn, points));
                        }
                    } catch (ParseException e) {
                        LOG.error(e.getMessage(), e);
                        return Collections.emptyList();
                    }
                })
                .parallel()
                .runOn(Schedulers.parallel())
                .doOnNext(t -> userPointDAO.generateSpanningTree(t.getT2().toText()))
                .sequential()
                .last()
                .map(Tuple2::getT1)
                .doOnNext(isochroneDAO::calculateIsochrone)
                .subscribe();
    }

    public byte[] calculateWKB(IsochroneDTO isochroneDTO) {
        return userPointDAO.generateWKB(isochroneDTO.getPoints());
    }

    @Override
    public CompletableFuture<Map<String, Map<String, Integer>>> calculatePopulation(String id) {
        return Mono.just(id)
                .map(UUID::fromString)
                .flatMapIterable(isochroneDAO::getVoronoiIsochrone)
                .flatMap(voronoi -> HttpClient.create()
                        .wiretap()
                        .headers(entries -> entries.add("Content-Type", "application/json"))
                        .post()
                        .uri(settingsFactory.getPopulationAPI() + "/population")
                        .send(ByteBufFlux
                                .fromString(Flux.just(String.format("{\"polygon\": \"%s\"}", voronoi.getGeom()))))
                        .response((resp, cont) ->
                        {
                            if (resp.status().code() == 200) {
                                return cont.aggregate().asString();
                            } else {
                                String message = resp.status().reasonPhrase();
                                int code = resp.status().code();
                                LOG.info(String.format("The request finished with error: %d %s. URI: %s", code, message,
                                        resp.uri()));
                                return Mono.empty();
                            }
                        })
                        .map(s -> gson.fromJson(s, PopulationApiDTO.class))
                        .map(response -> Tuples.of(voronoi, response)))
                .collect(populationResultCollector)
                .toFuture();
    }
}
