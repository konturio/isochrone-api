package io.kontur.isochrone.service;

import io.kontur.isochrone.dto.OsrmDistance;

import java.util.List;

public interface RoutingService {

    List<OsrmDistance> calculateDistancesForPoints(String wktSource, String wktDestination, String profile);
}
