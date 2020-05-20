package io.kontur.isochrone.processor;

import io.kontur.isochrone.dao.UserPointDAO;
import org.locationtech.jts.geom.Geometry;

import javax.inject.Inject;

public class WalkingTimeSpanningTreeGenerator extends SpanningTreeGenerator {

    public static final String MODE_NAME = "walking_time";
    private final UserPointDAO userPointDAO;

    @Inject
    public WalkingTimeSpanningTreeGenerator(UserPointDAO userPointDAO) {
        this.userPointDAO = userPointDAO;
    }

    @Override
    public void generateTree(Geometry geometry) {
        userPointDAO.generateSpanningTree(geometry.toText());
    }
}
