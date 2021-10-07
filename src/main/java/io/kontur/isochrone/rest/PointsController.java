package io.kontur.isochrone.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import io.kontur.isochrone.domain.enums.OsrmProfile;
import io.kontur.isochrone.dto.IsochroneDTO;
import io.kontur.isochrone.service.IsochroneCalculationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.locationtech.jts.io.WKTReader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Async;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

@RestController
@RequestMapping("/points")
public class PointsController {
    private final Gson gson = new Gson();

    private final static Logger LOG = LoggerFactory.getLogger(PointsController.class);
    private static final ObjectMapper mapper = new ObjectMapper();
    private static final WKTReader WKT_READER = new WKTReader();

    private final IsochroneCalculationService calculationService;
    private final ExecutorService executor;
    private final ArrayList<OsrmProfile> enabledOsrmProfiles;

    public PointsController(IsochroneCalculationService calculationService,
                            ExecutorService executor,
                            ArrayList<OsrmProfile> enabledOsrmProfiles) {
        this.calculationService = calculationService;
        this.executor = executor;
        this.enabledOsrmProfiles = enabledOsrmProfiles;
    }

    @Async
    @PutMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Appends point to isochrone. Returns isochrone calculation status")
    public Future<ObjectNode> create(@Parameter @RequestBody IsochroneDTO body) { //FYI OLD UI sends a single request with a MULTIPOINT
        try {
            //user input validation
            body.validateUserInput(WKT_READER);
        } catch (Exception e) {
            LOG.warn("/create: Bad Request: {}", e.getMessage(), e);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, null, e);
        }

        return CompletableFuture.supplyAsync(() -> calculationService.obtainIsochrone(body), executor)
            .whenComplete((r, e) -> {
                if (e == null) {
                    if (r == null) {
                        throw new ResponseStatusException(HttpStatus.NOT_FOUND);
                    }
                } else {
                    LOG.error(e.getMessage(), e);
                    if (e.getCause() instanceof IllegalArgumentException) {
                        throw new ResponseStatusException(HttpStatus.NOT_FOUND);
                    } else {
                        LOG.warn("/create: Internal Server Error: {}", e.getMessage(), e);
                        throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, null, e);
                    }
                }
            })
            .thenApply(r -> {
                ObjectNode node = mapper.createObjectNode();
                node.put("id", r.getId().toString());
                node.put("status", r.isCalculated());
                node.put("points", r.getPoints());
                node.put("shape", r.getShape());

                //todo check param names / agree with UI
                node.put("reversed", r.isReversed());
                node.put("profile", r.getOsrmProfile().toString());
                return node;
            });
    }

    @PutMapping(value = "/wkb", consumes = MediaType.APPLICATION_JSON_VALUE, produces = "application/wkb")
    @Operation(summary = "Returns wkb spanning tree points as WKB binary format",
        description = "Returns nothing if spanning tree has not been calculated yet")
    public Future<byte[]> wkb(@Parameter @RequestBody IsochroneDTO body) { //FYI OLD UI sends a separate request for each point with POINT() (not used by new UI)
        try {
            //user input validation
            body.validateUserInput(WKT_READER);
        } catch (Exception e) {
            LOG.warn("/wkb: Bad Request: {}", e.getMessage(), e);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, null, e);
        }

        //TODO: must be set in UI! agree with FE
        body.setOsrmProfile(OsrmProfile.CAR);
        body.setReversed(false);
        //end
        return CompletableFuture.supplyAsync(() -> calculationService.getTreeWKB(body), executor)
            .whenComplete((r, e) -> {
                if (e == null) {
                    if (r == null) {
                        throw new ResponseStatusException(HttpStatus.NOT_FOUND);
                    }
                } else {
                    LOG.error(e.getMessage(), e);
                    if (e.getCause() instanceof IllegalArgumentException) {
                        throw new ResponseStatusException(HttpStatus.NOT_FOUND);
                    } else {
                        LOG.warn("/wkb: Bad Request: {}", e.getMessage(), e);
                        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, null, e);
                    }
                }
            });
    }

    @GetMapping(value = "/profiles", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Returns available OSRM calculation profiles",
            description = "Returns available OSRM calculation profiles")
    public String profiles() {
        JsonObject jsonObject = new JsonObject();
        JsonArray array = new JsonArray();
        for (OsrmProfile value : enabledOsrmProfiles) {
            array.add(value.toString());
        }
        jsonObject.add(OsrmProfile.class.getSimpleName(), array);
        return gson.toJson(jsonObject);
    }

}
