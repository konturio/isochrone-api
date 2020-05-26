package io.kontur.isochrone.service;

import io.kontur.isochrone.dto.OsrmRouteSteps;
import org.locationtech.jts.geom.Point;

public interface RoutingService {

    OsrmRouteSteps calculateRouteBetweenTwoPoints(Point source, Point destination, String profile);
}
