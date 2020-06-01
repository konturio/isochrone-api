package io.kontur.isochrone.processor;

import io.kontur.isochrone.dao.UserPointDAO;
import io.kontur.isochrone.domain.CalculationQueueEntity;
import io.kontur.isochrone.domain.Isochrone;
import io.kontur.isochrone.domain.SpanningTreeEdge;
import io.kontur.isochrone.domain.UserPoint;
import io.kontur.isochrone.dto.OsrmDistance;
import io.kontur.isochrone.service.RoutingService;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.LineString;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.io.ParseException;
import org.locationtech.jts.io.WKTReader;

import javax.inject.Inject;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class CarDistanceSpanningTreeGenerator extends SpanningTreeGenerator {

    public static final String MODE_NAME = "car_distance";
    private static final String OSRM_PROFILE = "carShortest";
    private final UserPointDAO userPointDAO;
    private final RoutingService routingService;
    private final WKTReader wktReader = new WKTReader();
    private final int potentialDistance = 15500; //potential distance from point in meters

    @Inject
    public CarDistanceSpanningTreeGenerator(UserPointDAO userPointDAO,
                                            RoutingService routingService) {
        this.userPointDAO = userPointDAO;
        this.routingService = routingService;
    }

    @Override
    public void generateTree(Isochrone isochrone, Point geometry) {
        UserPoint userPoint = userPointDAO.getOrCreateUserPoint(geometry);
        userPointDAO.fillSpanningTreeCalculationQueue(userPoint, potentialDistance); //TODO too slow, 20-30 seconds

        Map<Long, Collection<Long>> processedNodes = new HashMap<>();

        System.out.println("Start time " + OffsetDateTime.now());

        Map<String, CalculationQueueEntity> roadSegmentsPoints = userPointDAO.getPointsToCalculateFromQueue(userPoint);
        while (!roadSegmentsPoints.isEmpty()) {
            String multipointWkt = roadSegmentsPoints
                    .keySet()
                    .stream()
                    .collect(Collectors.joining(",", "MULTIPOINT(", ")"));

            String source;
            String destination;
            if ("to".equals(isochrone.getDirection())) {
                source = multipointWkt;
                destination = userPoint.getGeom();
            } else {
                source = userPoint.getGeom();
                destination = multipointWkt;
            }
            List<OsrmDistance> osrmDistances = routingService
                    .calculateDistancesForPoints(source, destination, OSRM_PROFILE);

            List<SpanningTreeEdge> treeEdges = new ArrayList<>();

            for (OsrmDistance osrmDistance : osrmDistances) {
                Geometry point;
                if ("to".equals(isochrone.getDirection())) {
                    point = readGeometry(osrmDistance.getSourcePoint());
                } else {
                    point = readGeometry(osrmDistance.getDestinationPoint());

                }
                String wktPoint = point.toText();
                CalculationQueueEntity queueEntity = roadSegmentsPoints.get(wktPoint.substring(7, wktPoint.length() - 1));
                LineString line = (LineString)readGeometry(queueEntity.getGeometry());

                treeEdges.add(new SpanningTreeEdge(line.toText(), userPoint.getId(), osrmDistance.getDistance()));
            }


            //TODO calculate the second Z coordinate as end = start + distance when 'toPoint' direction?
            //TODO linestring start and end points are not correlate with routing direction.
            userPointDAO.addSpanningTreeEdges(treeEdges);

            userPointDAO.removeRoadSegmentFromQueue(roadSegmentsPoints.values(), userPoint.getId());

            roadSegmentsPoints = userPointDAO.getPointsToCalculateFromQueue(userPoint);
        }

        System.out.println("End time " + OffsetDateTime.now());

    }

    private Geometry readGeometry(String geom) {
        try {
            return  wktReader.read(geom);
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
    }
}
