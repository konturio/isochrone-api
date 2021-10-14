package io.kontur.isochrone.service;

import io.kontur.isochrone.dao.IsochroneDAO;
import io.kontur.isochrone.dao.UserPointDAO;
import io.kontur.isochrone.domain.Isochrone;
import io.kontur.isochrone.domain.IsochroneArea;
import io.kontur.isochrone.domain.enums.IsochroneProfile;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import reactor.core.publisher.FluxSink;
import reactor.core.publisher.Mono;

import java.util.*;
import java.util.concurrent.CompletableFuture;

@Component
public class IsochroneCalculationServiceImpl implements IsochroneCalculationService {

    private static final Logger LOG = LoggerFactory.getLogger(IsochroneCalculationServiceImpl.class);

    private final UserPointDAO userPointDAO;
    private final IsochroneDAO isochroneDAO;
    private final PopulationService populationService;
    private final FluxSink<Isochrone> calculationSink;
    private final WKTReader wktReader = new WKTReader();

    @Autowired(required = false)
    @Qualifier("overrideIsochroneProfile")
    private IsochroneProfile overrideIsochroneProfile;

    @Autowired(required = false)
    @Qualifier("overrideReversedIsochrone")
    private Boolean overrideReversedIsochrone;

    public IsochroneCalculationServiceImpl(UserPointDAO userPointDAO, IsochroneDAO isochroneDAO,
                                           PopulationService populationService, FluxSink<Isochrone> calculationSink) {
        this.userPointDAO = userPointDAO;
        this.isochroneDAO = isochroneDAO;
        this.populationService = populationService;
        this.calculationSink = calculationSink;
    }


    public Isochrone obtainIsochrone(IsochroneDTO isochroneDTO) {
        Isochrone isochrone = null;

        if (overrideIsochroneProfile != null) {
            isochroneDTO.setIsochroneProfile(overrideIsochroneProfile);
        }

        if (overrideReversedIsochrone != null) {
            isochroneDTO.setReversed(overrideReversedIsochrone);
        }

        if (isochroneDTO.getId() != null) {
            isochrone = isochroneDAO.getById(isochroneDTO.getId())
                .orElse(null);
        }

        if (isochrone == null) {
            isochrone = isochroneDAO.createOrGetByParams(isochroneDTO.getPoints(), isochroneDTO.getShape(),
                    isochroneDTO.getReversed(), isochroneDTO.getIsochroneProfile());
        }

        if (!isochrone.isCalculated() && StringUtils.isNotBlank(isochrone.getPoints())) {
            calculationSink.next(isochrone);
        }
        return isochrone;
    }

    public byte[] getTreeWKB(IsochroneDTO isochroneDTO) {
        if (overrideIsochroneProfile != null) {
            isochroneDTO.setIsochroneProfile(overrideIsochroneProfile);
        }

        if (overrideReversedIsochrone != null) {
            isochroneDTO.setReversed(overrideReversedIsochrone);
        }

        return userPointDAO.getTreeWKB(isochroneDTO.getPoints(), isochroneDTO.getReversed(),
                isochroneDTO.getIsochroneProfile());
    }

    @Override
    public CompletableFuture<Map<String, Map<String, Integer>>> calculatePopulation(String id) {
        return Mono.just(id)
            .map(UUID::fromString)
            .flatMapIterable(isochroneDAO::getVoronoiIsochrone)
            .switchIfEmpty(Mono
                .just(id)
                .map(s -> isochroneDAO.getById(UUID.fromString(s)))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .filter(this::filterOnePointIsochrone)
                .flatMapIterable(this::convertIsochroneIntoVoronoi))
            .collectList()
            .filter(CollectionUtils::isNotEmpty)
            .flatMap(this::callPopulationApi)
            .doOnError(e -> LOG.error("Error while calculating population: {}", e.getMessage(), e))
            .toFuture();
    }

    private boolean filterOnePointIsochrone(Isochrone isochrone) {
        try {
            final Geometry points = wktReader.read(isochrone.getPoints());
            return points.getNumGeometries() == 1;
        } catch (ParseException e) {
            LOG.error(e.getMessage(), e);
            return false;
        }
    }

    private List<IsochroneVoronoiDTO> convertIsochroneIntoVoronoi(Isochrone isochrone) {
        List<IsochroneVoronoiDTO> voronoiDTOS = new ArrayList<>();
        final List<IsochroneArea> areas = isochroneDAO.getIsochroneAreas(isochrone.getId());
        areas.forEach(isochroneArea -> {
            final IsochroneVoronoiDTO voronoiDTO = new IsochroneVoronoiDTO();
            voronoiDTO.setPointCoord(isochrone.getPoints());
            voronoiDTO.setMin(isochroneArea.getMin());
            voronoiDTO.setGeom(isochroneArea.getGeom());
            voronoiDTOS.add(voronoiDTO);
        });
        return voronoiDTOS;
    }

    private Mono<Map<String, Map<String, Integer>>> callPopulationApi(List<IsochroneVoronoiDTO> isochrones) {
        Map<String, IsochroneVoronoiDTO> uuidVoronoiMap = new HashMap<>();
        isochrones.forEach(dto -> uuidVoronoiMap.put(UUID.randomUUID().toString(), dto));
        List<PopulationApiInputDTO> apiInput = new ArrayList<>();
        Map<String, Map<String, Integer>> resultMap = new HashMap<>();
        uuidVoronoiMap.forEach((uuid, voronoiDTO) -> {
            PopulationApiInputDTO inputDTO = new PopulationApiInputDTO();
            inputDTO.setId(uuid);
            inputDTO.setGeometry(voronoiDTO.getGeom());
            apiInput.add(inputDTO);

            //init result map
            resultMap.computeIfAbsent(voronoiDTO.getPointCoord(), s -> new HashMap<>());
        });

        return populationService.getDtos(apiInput)
            .doOnNext(outputDTO -> {
                IsochroneVoronoiDTO isochroneVoronoiDTO = uuidVoronoiMap.get(outputDTO.getId());
                if (isochroneVoronoiDTO != null) {
                    Map<String, Integer> pointPopulationMap = resultMap.get(isochroneVoronoiDTO.getPointCoord());
                    if (pointPopulationMap != null) {
                        pointPopulationMap.put(String.valueOf(isochroneVoronoiDTO.getMin()), outputDTO.getStatistic().getPopulation());
                    }
                }
            })
            .doOnError(e -> LOG.error("Error while calling population api: {}", e.getMessage(), e))
            .last(new PopulationApiOutputDTO())
            .map(response -> resultMap);

    }
}
