package io.kontur.isochrone.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.kontur.isochrone.dto.OsrmDistance;

import javax.ws.rs.client.WebTarget;
import javax.ws.rs.core.Response;
import java.util.List;

public class RoutingServiceImpl implements RoutingService {

    private final WebTarget routerAPI;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public RoutingServiceImpl(WebTarget routerAPI) {
        this.routerAPI = routerAPI;
    }

    @Override
    public List<OsrmDistance> calculateDistancesForPoints(String source, String destination, String profile) {
        WebTarget webTarget = routerAPI
                .queryParam("destination", destination)
                .queryParam("sources", source)
                .queryParam("profile", profile);
        Response response = webTarget
                .request()
                .get();

        if (response.getStatus() != 200) {
            throw new RuntimeException(String.format("%s URI: %s", response.readEntity(String.class), webTarget.toString()));
        }
        String json = response.readEntity(String.class);

        try {
            return objectMapper.readValue(json, new TypeReference<List<OsrmDistance>>() {});
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}
