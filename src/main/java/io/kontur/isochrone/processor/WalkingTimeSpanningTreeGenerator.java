package io.kontur.isochrone.processor;

import io.kontur.isochrone.dao.UserPointDAO;
import io.kontur.isochrone.domain.Isochrone;
import io.kontur.isochrone.domain.UserPoint;
import org.locationtech.jts.geom.Point;

import javax.inject.Inject;

public class WalkingTimeSpanningTreeGenerator extends SpanningTreeGenerator {

    public static final String MODE_NAME = "walking_time";
    private final UserPointDAO userPointDAO;

    @Inject
    public WalkingTimeSpanningTreeGenerator(UserPointDAO userPointDAO) {
        this.userPointDAO = userPointDAO;
    }

    @Override
    public void generateTree(Isochrone isochrone, Point geometry) {
        // TODO add direction(to point) calculation

        UserPoint userPoint = userPointDAO.getOrCreateUserPoint(geometry);
        if (userPoint == null) return;
        userPointDAO.generateSpanningTree(userPoint);
    }
}
