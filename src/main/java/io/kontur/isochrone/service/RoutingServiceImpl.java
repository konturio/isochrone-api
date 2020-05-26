package io.kontur.isochrone.service;

import com.jayway.jsonpath.DocumentContext;
import com.jayway.jsonpath.JsonPath;
import com.jayway.jsonpath.TypeRef;
import io.kontur.isochrone.dto.OsrmRouteSteps;
import org.locationtech.jts.geom.Point;

import javax.ws.rs.client.ClientBuilder;
import javax.ws.rs.core.Response;
import java.util.List;

public class RoutingServiceImpl implements RoutingService {

    private final String routerAPI;

    public RoutingServiceImpl(String routerAPI) {
        this.routerAPI = routerAPI;
    }

    @Override
    public OsrmRouteSteps calculateRouteBetweenTwoPoints(Point source, Point destination, String profile) {
        Response response = ClientBuilder.newClient().target(routerAPI).path("route")
                .queryParam("destination", destination.toText())
                .queryParam("source", source.toText())
                .queryParam("alternatives", 0)
                .queryParam("profile", profile)
                .queryParam("steps", "false")
                .queryParam("overview", "full")
                .queryParam("annotations", "true")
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
