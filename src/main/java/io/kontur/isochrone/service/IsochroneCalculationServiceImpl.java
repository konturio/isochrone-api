package io.kontur.isochrone.service;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.google.inject.Inject;
import io.kontur.isochrone.config.IsochroneApiSettingsFactory;
import io.kontur.isochrone.dao.IsochroneDAO;
import io.kontur.isochrone.dao.UserPointDAO;
import io.kontur.isochrone.domain.Isochrone;
import io.kontur.isochrone.domain.IsochroneArea;
import io.kontur.isochrone.dto.IsochroneDTO;
import io.kontur.isochrone.dto.IsochroneVoronoiDTO;
import io.kontur.isochrone.dto.PopulationApiInputDTO;
import io.kontur.isochrone.dto.PopulationApiOutputDTO;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.io.ParseException;
import org.locationtech.jts.io.WKTReader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import reactor.core.publisher.Flux;
import reactor.core.publisher.FluxSink;
import reactor.core.publisher.Mono;
import reactor.netty.ByteBufFlux;
import reactor.netty.http.client.HttpClient;

import java.util.*;
import java.util.concurrent.CompletableFuture;

public class IsochroneCalculationServiceImpl implements IsochroneCalculationService {

    private static final Logger LOG = LoggerFactory.getLogger(IsochroneCalculationServiceImpl.class);
    private static final Gson gson = new Gson();

    private final UserPointDAO userPointDAO;
    private final IsochroneDAO isochroneDAO;
    private final IsochroneApiSettingsFactory settingsFactory;
    private final FluxSink<Isochrone> calculationSink;
    private final WKTReader wktReader = new WKTReader();

    @Inject
    public IsochroneCalculationServiceImpl(UserPointDAO userPointDAO, IsochroneDAO isochroneDAO,
                                           IsochroneApiSettingsFactory settingsFactory,
                                           FluxSink<Isochrone> calculationProcessor) {
        this.userPointDAO = userPointDAO;
        this.isochroneDAO = isochroneDAO;
        this.settingsFactory = settingsFactory;

        calculationSink = calculationProcessor;
    }

    public Isochrone obtainIsochrone(IsochroneDTO isochroneDTO) {
        Isochrone isochrone = null;

        if (isochroneDTO.getId() != null) {
            isochrone = isochroneDAO.getById(isochroneDTO.getId())
                    .orElse(null);
        }

        if (isochrone == null) {
            isochrone = isochroneDAO.getByGeometries(isochroneDTO.getPoints(), isochroneDTO.getShape())
                    .orElse(null);
        }

        if (isochrone == null) {
            isochrone = isochroneDAO.create(isochroneDTO);
        }

        if (!isochrone.isCalculated() && StringUtils.isNotBlank(isochrone.getPoints())) {
            calculationSink.next(isochrone);
        }
        return isochrone;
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
                .switchIfEmpty(Mono
                        .just(id)
                        .map(s -> isochroneDAO.getById(UUID.fromString(s)))
                        .filter(Optional::isPresent)
                        .map(Optional::get)
                        .filter(isochrone -> {
                            try {
                                final Geometry points = wktReader.read(isochrone.getPoints());
                                return points.getNumGeometries() == 1;
                            } catch (ParseException e) {
                                LOG.error(e.getMessage(), e);
                                return false;
                            }
                        })
                        .map(isochrone -> {
                            List<IsochroneVoronoiDTO> voronoiDTOS = new ArrayList<>();
                            final List<IsochroneArea> areas = isochroneDAO
                                    .getIsochroneAreas(isochrone.getId());
                            areas.forEach(isochroneArea -> {
                                final IsochroneVoronoiDTO voronoiDTO = new IsochroneVoronoiDTO();
                                voronoiDTO.setPointCoord(isochrone.getPoints());
                                voronoiDTO.setMin(isochroneArea.getMin());
                                voronoiDTO.setGeom(isochroneArea.getGeom());
                                voronoiDTOS.add(voronoiDTO);
                            });
                            return voronoiDTOS;
                        }))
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
                                            v.put(String.valueOf(isochroneVoronoiDTO.getMin()),
                                                    dto.getStatistic().getPopulation());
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
