package io.kontur.isochrone.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.google.inject.Inject;
import io.kontur.isochrone.dto.IsochroneDTO;
import io.kontur.isochrone.service.IsochroneCalculationService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.apache.commons.lang3.StringUtils;
import org.glassfish.jersey.server.ManagedAsync;
import org.locationtech.jts.io.ParseException;
import org.locationtech.jts.io.WKTReader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.ws.rs.Consumes;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.container.AsyncResponse;
import javax.ws.rs.container.Suspended;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;

@Api(value = "Points")
@Path("/points")
public class PointsController {

    private final static Logger LOG = LoggerFactory.getLogger(PointsController.class);
    private static final ObjectMapper mapper = new ObjectMapper();
    private static final WKTReader WKT_READER = new WKTReader();

    private final IsochroneCalculationService calculationService;
    private final ExecutorService executor;

    @Inject
    public PointsController(IsochroneCalculationService calculationService,
                            ExecutorService executor) {
        this.calculationService = calculationService;
        this.executor = executor;
    }

    @PUT
    @ManagedAsync
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @ApiOperation(value = "Appends point to isochrone. Returns isochrone calculation status")
    public void create(@ApiParam IsochroneDTO body, @Suspended AsyncResponse response) {
        try {
            //user input validation
            if (StringUtils.isNotBlank(body.getPoints())) {
                WKT_READER.read(body.getPoints());
            }
            if (StringUtils.isNotBlank(body.getShape())) {
                WKT_READER.read(body.getShape());
            }
        } catch (Exception e) {
            response.resume(Response.noContent().status(Response.Status.BAD_REQUEST).build());
            return;
        }

        CompletableFuture.supplyAsync(() -> calculationService.obtainIsochrone(body), executor)
                .whenComplete((r, e) -> {
                    if (e == null) {
                        if (r == null) {
                            response.resume(Response.noContent().status(Response.Status.NOT_FOUND).build());
                        } else {
                            ObjectNode node = mapper.createObjectNode();
                            node.put("id", r.getId().toString());
                            node.put("status", r.isCalculated());
                            node.put("points", r.getPoints());
                            node.put("shape", r.getShape());
                            response.resume(node);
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

    @PUT
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces("application/wkb")
    @Path("/wkb")
    @ApiOperation(value = "Returns wkb spanning tree points as WKB binary format",
            notes = "Returns nothing if spanning tree has not been calculated yet")
    public void wkb(@ApiParam IsochroneDTO body, @Suspended AsyncResponse response) {
        try {
            //user input validation
            WKT_READER.read(body.getPoints());
            WKT_READER.read(body.getShape());
        } catch (ParseException e) {
            response.resume(Response.noContent().status(Response.Status.BAD_REQUEST));
        }

        CompletableFuture.supplyAsync(() -> calculationService.calculateWKB(body), executor)
                .whenComplete((r, e) -> {
                    if (e == null) {
                        if (r == null) {
                            response.resume(Response.noContent().status(Response.Status.NOT_FOUND).build());
                        } else {
                            response.resume(r);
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


}
