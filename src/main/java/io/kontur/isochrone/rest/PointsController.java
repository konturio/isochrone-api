package io.kontur.isochrone.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.google.inject.Inject;
import io.kontur.isochrone.dao.IsochroneDAO;
import io.kontur.isochrone.dao.UserPointDAO;
import io.kontur.isochrone.domain.Isochrone;
import org.glassfish.jersey.server.ManagedAsync;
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

import javax.ws.rs.Consumes;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.container.AsyncResponse;
import javax.ws.rs.container.Suspended;
import javax.ws.rs.core.MediaType;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Path("/points")
public class PointsController {

    private static final Logger LOG = LoggerFactory.getLogger(PointsController.class);
    private static final ObjectMapper mapper = new ObjectMapper();
    private static final WKTReader wktReader = new WKTReader();

    private final UserPointDAO userPointDAO;
    private final IsochroneDAO isochroneDAO;

    @Inject
    public PointsController(UserPointDAO userPointDAO, IsochroneDAO isochroneDAO) {
        this.userPointDAO = userPointDAO;
        this.isochroneDAO = isochroneDAO;
    }

    @PUT
    @ManagedAsync
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public void create(Isochrone body, @Suspended AsyncResponse response) {
        Mono.just(body)
                .map(isochroneDAO::getOrCreate)
                .doOnNext(isochrone -> {
                    ObjectNode node = mapper.createObjectNode();
                    node.put("id", isochrone.getId().toString());
                    node.put("status", isochrone.isCalculated());
                    response.resume(node);
                })
                .filter(Isochrone::isNew)
                .flatMapIterable(isochrone -> {
                    try {
                        Geometry points = wktReader.read(isochrone.getPoints());
                        if (points instanceof GeometryCollection) {
                            List<Tuple2<Isochrone, Geometry>> result = new ArrayList<>();
                            for (int i = 0; i < points.getNumGeometries(); i++) {
                                result.add(Tuples.of(isochrone, points.getGeometryN(i)));
                            }
                            return result;
                        } else {
                            return Collections.singletonList(Tuples.of(isochrone, points));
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
}
