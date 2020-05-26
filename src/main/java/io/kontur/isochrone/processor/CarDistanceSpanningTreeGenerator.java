package io.kontur.isochrone.processor;

import io.kontur.isochrone.dao.UserPointDAO;
import io.kontur.isochrone.domain.Isochrone;
import io.kontur.isochrone.domain.IsochroneRoadSegment;
import io.kontur.isochrone.domain.UserPoint;
import io.kontur.isochrone.dto.OsrmRouteSteps;
import io.kontur.isochrone.service.RoutingService;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.io.ParseException;
import org.locationtech.jts.io.WKTReader;

import javax.inject.Inject;
import java.time.OffsetDateTime;
import java.util.*;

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
        userPointDAO.fillSpanningTreeCalculationQueue(userPoint, potentialDistance);

        Map<Long, Collection<Long>> processedNodes = new HashMap<>();

        System.out.println("Start time " + OffsetDateTime.now());

        for (Optional<IsochroneRoadSegment> futherstRoadSegment = userPointDAO.getFutherstRoadSegmentFromQueue(userPoint);
             futherstRoadSegment.isPresent();
             futherstRoadSegment = userPointDAO.getFutherstRoadSegmentFromQueue(userPoint)) {

            //TODO check direction, interchange source and destination if needed
            IsochroneRoadSegment roadSegment = futherstRoadSegment.get();
            OsrmRouteSteps steps = routingService
                    .calculateRouteBetweenTwoPoints(readPoint(userPoint.getGeom()), readPoint(roadSegment.getPointGeometry()),
                            OSRM_PROFILE);



            Double totalDistance = calculateTreeByGeometries(userPoint, steps, processedNodes);
//            Double totalDistance = calculateTreeByNodeIds(userPoint, steps);

            userPointDAO.removeRoadSegmentFromQueue(roadSegment.getSegmentId(), userPoint.getId());

            System.out.println(totalDistance);

        }
        System.out.println("End time " + OffsetDateTime.now());

    }

    private Double calculateTreeByGeometries(UserPoint userPoint, OsrmRouteSteps steps, Map<Long, Collection<Long>> processedNodes) {
        Double totalDistance = 0d;
        for (int i = 0; i < steps.getNodes().size() - 1; i++) {
            Long nodeFrom = steps.getNodes().get(i);
            Long nodeTo = steps.getNodes().get(i + 1);
            Point startPoint = readPoint(steps.getCoordinates().get(i));
            Point endPoint = readPoint(steps.getCoordinates().get(i + 1));
            Double edgeDistance = steps.getDistance().get(i);
            Double startDistance = totalDistance;
            totalDistance += edgeDistance;

            if (startDistance > potentialDistance) {
                break;
            }

            if (checkIfSegmentWasProcessed(nodeFrom, nodeTo, processedNodes)) {
                continue;
            }
            userPointDAO.addSpanningTreeEdge(userPoint.getId(), startPoint, endPoint, startDistance, totalDistance);
            boolean removed = userPointDAO.removeRoadSegmentFromQueue(startPoint, endPoint, userPoint.getId());
            if (removed || i < steps.getNodes().size() - 2) {
                //do not remove mark last two nodes as processed if they were not removed from DB.
                //Thus calculation will be repeated for second to the last node.
                markSegmentAsProcessed(nodeFrom, nodeTo, processedNodes);
            }
        }
        return totalDistance;
    }

    private boolean checkIfSegmentWasProcessed(Long nodeFrom, Long nodeTo, Map<Long, Collection<Long>> processedNodes) {
        return processedNodes.get(nodeFrom) != null && processedNodes.get(nodeFrom).contains(nodeTo);
    }

    private void markSegmentAsProcessed(Long nodeFrom, Long nodeTo, Map<Long, Collection<Long>> processedNodes) {
        processedNodes.compute(nodeFrom, (from, tos) -> {
            if (tos == null) {
                tos = new ArrayList<>();
            }
            tos.add(nodeTo);
            return tos;
        });
    }

//    private Double calculateTreeByNodeIds(UserPoint userPoint, OsrmRouteSteps steps) {
//        Double totalDistance = 0d;
//        for (int i = 0; i < steps.getNodes().size() - 1; i++) {
//            Long startPointId = steps.getNodes().get(i);
//            Long endPointId = steps.getNodes().get(i + 1);
//            Double edgeDistance = steps.getDistance().get(i);
//            userPointDAO.addSpanningTreeEdge(userPoint.getId(), startPointId, endPointId, totalDistance,
//                    totalDistance + edgeDistance);
//            totalDistance += edgeDistance;
//            int removedSegments = userPointDAO.removeRoadSegmentFromQueue(startPointId, endPointId, userPoint.getId());
//        }
//        return totalDistance;
//    }

    private Point readPoint(List<Double> coordinates) {
        return readPoint(String.format("POINT (%s %s)", coordinates.get(0), coordinates.get(1)));
    }

    private Point readPoint(String geom) {
        try {
            return (Point) wktReader.read(geom);
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
    }
}
