package io.kontur.isochrone.rest;

import io.kontur.isochrone.dao.IsochroneDAO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import javax.inject.Inject;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.container.AsyncResponse;
import javax.ws.rs.container.Suspended;
import javax.ws.rs.core.Response;

/**
 * Provides access to Isochrones.
 *
 * @author Oleg Kurbatov &lt;okurbatov@objectstyle.com&gt;
 */
@Api(value = "Isochrone")
@Path("isochrone")
public class IsochroneController {
    
    private final IsochroneDAO dao;
    
    private final ExecutorService executor;

    @Inject
    public IsochroneController(IsochroneDAO dao, ExecutorService executor) {
        this.dao = dao;
        this.executor = executor;
    }
    
    @GET
    @Path("{id}")
    @Produces("application/json")
    @ApiOperation(value = "Returns an isochrone tile by isochrone id, tile zoom, x and y")
    public void getGeojsonById(
            @ApiParam("String representation of UUID") @PathParam("id") String id,
            @ApiParam("Zoom") @PathParam("zoom") Integer zoom,
            @ApiParam("x") @PathParam("x") Integer x,
            @ApiParam("y") @PathParam("y") Integer y,
            @Suspended AsyncResponse response
    ) {
        CompletableFuture.supplyAsync(() -> dao.getGeojsonById(id), executor)
                .whenComplete((r, e) -> {
                    if (e == null) {
                        if (r == null) {
                            response.resume(Response.noContent().status(Response.Status.NOT_FOUND).build());
                        } else {
                            response.resume(r);
                        }
                    } else {
                        if (e.getCause() instanceof IllegalArgumentException) {
                            response.resume(Response.noContent().status(Response.Status.NOT_FOUND).build());
                        } else {
                            response.resume(e);
                        }
                    }
                });
    }
    
    @GET
    @Path("{id}/{zoom}/{x}/{y}")
    @Produces("application/vnd.mapbox-vector-tile")
    @ApiOperation(value = "Returns an isochrone tile by isochrone id, tile zoom, x and y")
    public void getTileById(
            @ApiParam("String representation of UUID") @PathParam("id") String id,
            @ApiParam("Zoom") @PathParam("zoom") Integer zoom,
            @ApiParam("x") @PathParam("x") Integer x,
            @ApiParam("y") @PathParam("y") Integer y,
            @Suspended AsyncResponse response
    ) {
        CompletableFuture.supplyAsync(() -> dao.getTileById(id, zoom, x ,y), executor)
                .whenComplete((r, e) -> {
                    if (e == null) {
                        if (r == null) {
                            response.resume(Response.noContent().status(Response.Status.NOT_FOUND).build());
                        } else {
                            response.resume(r.data);
                        }
                    } else {
                        if (e.getCause() instanceof IllegalArgumentException) {
                            response.resume(Response.noContent().status(Response.Status.NOT_FOUND).build());
                        } else {
                            response.resume(e);
                        }
                    }
                });
    }
    
}
