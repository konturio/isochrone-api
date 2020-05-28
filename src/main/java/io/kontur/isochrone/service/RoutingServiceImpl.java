package io.kontur.isochrone.service;

import com.jayway.jsonpath.DocumentContext;
import com.jayway.jsonpath.JsonPath;
import com.jayway.jsonpath.TypeRef;
import io.kontur.isochrone.dto.OsrmRouteSteps;
import org.locationtech.jts.geom.Point;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.ws.rs.client.WebTarget;
import javax.ws.rs.core.Response;
import java.util.List;

public class RoutingServiceImpl implements RoutingService {

    private final Logger LOG = LoggerFactory.getLogger(RoutingServiceImpl.class);

    private final WebTarget routerAPI;

    public RoutingServiceImpl(WebTarget routerAPI) {
        this.routerAPI = routerAPI;
    }

    @Override
    public OsrmRouteSteps calculateRouteBetweenTwoPoints(Point source, Point destination, String profile) {

        WebTarget webTarget = routerAPI
                .queryParam("destination", destination.toText())
                .queryParam("source", source.toText())
                .queryParam("alternatives", 0)
                .queryParam("profile", profile)
                .queryParam("steps", "false")
                .queryParam("overview", "full")
                .queryParam("annotations", "true");

        LOG.info("Making request: {}", webTarget.toString());

        Response response = webTarget
                .request()
                .get();

        if (response.getStatus() != 200) {
            throw new RuntimeException(response.readEntity(String.class));
        }

        String json = response.readEntity(String.class);
        DocumentContext context = JsonPath.parse(json);
        OsrmRouteSteps routeSteps = context.read("$[0].legs[0].annotation", OsrmRouteSteps.class);
        routeSteps.setCoordinates(context.read("$[0].coordinates", new TypeRef<List<List<Double>>>() {}));
        return routeSteps;
    }
}
