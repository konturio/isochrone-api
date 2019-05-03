package io.kontur.isochrone.service;

import com.google.inject.Inject;
import io.kontur.isochrone.dao.IsochroneDAO;
import io.kontur.isochrone.dao.UserPointDAO;
import io.kontur.isochrone.domain.Isochrone;
import io.kontur.isochrone.dto.IsochroneDTO;
import io.kontur.isochrone.rest.PointsController;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryCollection;
import org.locationtech.jts.io.ParseException;
import org.locationtech.jts.io.WKTReader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import reactor.util.function.Tuple2;
import reactor.util.function.Tuples;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class IsochroneCalculationServiceImpl implements IsochroneCalculationService {

    private static final Logger LOG = LoggerFactory.getLogger(PointsController.class);
    private static final WKTReader wktReader = new WKTReader();

    private final UserPointDAO userPointDAO;
    private final IsochroneDAO isochroneDAO;

    @Inject
    public IsochroneCalculationServiceImpl(UserPointDAO userPointDAO, IsochroneDAO isochroneDAO) {
        this.userPointDAO = userPointDAO;
        this.isochroneDAO = isochroneDAO;
    }

    public Isochrone obtainIsochrone(IsochroneDTO isochroneDTO) {
        if (isochroneDTO.getId() != null) {
            Optional<Isochrone> existingIsochrone = isochroneDAO.getById(isochroneDTO.getId());
            if (existingIsochrone.isPresent()) {
                return existingIsochrone.get();
            }
        }
        Optional<Isochrone> existingIsochrone = isochroneDAO.getByGeometries(isochroneDTO.getPoints(), isochroneDTO.getShape());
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

}
