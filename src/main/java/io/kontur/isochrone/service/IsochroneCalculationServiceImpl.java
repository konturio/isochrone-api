package io.kontur.isochrone.service;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.google.inject.Inject;
import io.kontur.isochrone.config.IsochroneApiSettingsFactory;
import io.kontur.isochrone.dao.IsochroneDAO;
import io.kontur.isochrone.dao.UserPointDAO;
import io.kontur.isochrone.domain.Isochrone;
import io.kontur.isochrone.dto.*;
import org.apache.commons.collections.CollectionUtils;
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

public class IsochroneCalculationServiceImpl implements IsochroneCalculationService {

    private static final Logger LOG = LoggerFactory.getLogger(IsochroneCalculationServiceImpl.class);
    private static final WKTReader wktReader = new WKTReader();
    private static final Gson gson = new Gson();

    private final UserPointDAO userPointDAO;
    private final IsochroneDAO isochroneDAO;
    private final IsochroneApiSettingsFactory settingsFactory;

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
                .map(isochroneDAO::getVoronoiIsochrone)
                .filter(CollectionUtils::isNotEmpty)
                .flatMap(isochrones -> {
                    Map<String, IsochroneVoronoiDTO> voronoiMap = new HashMap<>();
                    isochrones.forEach(dto -> voronoiMap.put(UUID.randomUUID().toString(), dto));
                    List<PopulationApiInputDTO> apiInput = new ArrayList<>();
                    Map<String, Map<String, Integer>> resultMap = new HashMap<>();
                    voronoiMap.forEach((key, value) -> {
                        PopulationApiInputDTO inputDTO = new PopulationApiInputDTO();
                        inputDTO.setId(key);
                        inputDTO.setGeometry(value.getGeom());
                        apiInput.add(inputDTO);

                        //init result map
                        resultMap.computeIfAbsent(value.getPointCoord(), s -> new HashMap<>());
                    });

                    return HttpClient.create()
                            .wiretap()
                            .headers(entries -> entries.add("Content-Type", "application/json"))
                            .post()
                            .uri(settingsFactory.getPopulationAPI() + "/population/several")
                            .send(ByteBufFlux.fromString(Flux.just(gson.toJson(apiInput))))
                            .responseSingle((resp, cont) ->
                            {
                                if (resp.status().code() == 200) {
                                    return cont.asString();
                                } else {
                                    String message = resp.status().reasonPhrase();
                                    int code = resp.status().code();
                                    LOG.info(String.format("The request finished with error: %d %s. URI: %s", code,
                                            message,
                                            resp.uri()));
                                    return Mono.empty();
                                }
                            })
                            .map(s -> (List<PopulationApiOutputDTO>) gson
                                    .fromJson(s, new TypeToken<List<PopulationApiOutputDTO>>() {
                                    }.getType()))
                            .doOnNext(list -> {
                                list.forEach(dto -> {
                                    IsochroneVoronoiDTO isochroneVoronoiDTO = voronoiMap.get(dto.getId());
                                    if (isochroneVoronoiDTO != null) {
                                        resultMap.computeIfPresent(isochroneVoronoiDTO.getPointCoord(), (k, v) -> {
                                            v.put(String.valueOf(isochroneVoronoiDTO.getMin()), dto.getStatistic().getPopulation());
                                            return v;
                                        });
                                    }
                                });
                            })
                            .map(response -> resultMap);
                })
                .toFuture();
    }
}
