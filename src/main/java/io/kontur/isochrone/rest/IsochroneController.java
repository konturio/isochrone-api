package io.kontur.isochrone.rest;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import io.kontur.isochrone.dao.IsochroneDAO;
import io.kontur.isochrone.service.IsochroneCalculationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Controller;

import javax.inject.Inject;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.container.AsyncResponse;
import javax.ws.rs.container.Suspended;
import javax.ws.rs.core.CacheControl;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;

/**
 * Provides access to Isochrones.
 *
 * @author Oleg Kurbatov &lt;okurbatov@objectstyle.com&gt;
 */
@Component
@Controller
@Path("/isochrone")
public class IsochroneController {

    private final static Logger LOG = LoggerFactory.getLogger(IsochroneController.class);

    private final IsochroneDAO dao;
    private final ExecutorService executor;
    private final IsochroneCalculationService calculationService;
    private final Gson gson = new Gson();
    private final int isochroneIntervalSeconds;
    private final int isochroneTimeLimitSeconds;

    @Inject
    public IsochroneController(IsochroneDAO dao, ExecutorService executor,
                               IsochroneCalculationService calculationService,
                               @Qualifier("isochroneTimeLimitSeconds") Integer isochroneTimeLimitSeconds,
                               @Qualifier("isochroneIntervalSeconds") Integer isochroneIntervalSeconds) {
        this.dao = dao;
        this.executor = executor;
        this.calculationService = calculationService;
        this.isochroneTimeLimitSeconds = isochroneTimeLimitSeconds;
        this.isochroneIntervalSeconds = isochroneIntervalSeconds;
    }

    @GET
    @Path("{id}/{zoom}/{x}/{y}")
    @Produces("application/vnd.mapbox-vector-tile")
    @Operation(summary = "Returns an isochrone tile by isochrone id, tile zoom, x and y")
    public void getTileById(
        @Parameter(description = "String representation of UUID") @PathParam("id") String id,
        @Parameter(description = "Zoom") @PathParam("zoom") Integer zoom,
        @Parameter(description = "x") @PathParam("x") Integer x,
        @Parameter(description = "y") @PathParam("y") Integer y,
        @Suspended AsyncResponse response
    ) {
        CompletableFuture.supplyAsync(() -> dao.getTileById(id, zoom, x, y), executor)
            .whenComplete((r, e) -> {
                if (e == null) {
                    if (r == null) {
                        response.resume(Response.noContent().status(Response.Status.NOT_FOUND).build());
                    } else {
                        Response.ResponseBuilder builder = Response.ok(r.data);
                        CacheControl cc = new CacheControl();
                        cc.setMaxAge(3600);
                        builder.cacheControl(cc);
                        response.resume(builder.build());
                    }
                } else {
                    LOG.error(e.getMessage(), e);
                    if (e.getCause() instanceof IllegalArgumentException) {
                        response.resume(Response.noContent().status(Response.Status.NOT_FOUND).build());
                    } else {
                        response.resume(e);
                    }
                }
            });
    }

    @GET
    @Path("population/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Returns an isochrone population by isochrone id")
    public void getPopulation(
        @Parameter(description = "String representation of UUID") @PathParam("id") String id,
        @Suspended AsyncResponse response
    ) {
        calculationService.calculatePopulation(id)
            .whenComplete((r, e) -> {
                if (e == null) {
                    if (r == null) {
                        response.resume(Response.noContent().status(Response.Status.NO_CONTENT).build());
                    } else {
                        Response.ResponseBuilder builder = Response.ok(gson.toJson(r));
                        CacheControl cc = new CacheControl();
                        cc.setMaxAge(3600);
                        builder.cacheControl(cc);
                        response.resume(builder.build());
                    }
                } else {
                    LOG.error(e.getMessage(), e);
                    if (e.getCause() instanceof IllegalArgumentException) {
                        response.resume(Response.noContent().status(Response.Status.NOT_FOUND).build());
                    } else {
                        response.resume(e);
                    }
                }
            });
    }

    @GET
    @Path("configuration")
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Returns isochrone configuration parameters")
    public String getIsochroneConfig() {
        JsonObject result = new JsonObject();
        result.addProperty("min_value", 0);
        result.addProperty("step_size", isochroneIntervalSeconds / 60);
        result.addProperty("max_value", isochroneTimeLimitSeconds / 60);

        return gson.toJson(result);
    }

}
