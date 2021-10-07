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
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * Provides access to Isochrones.
 *
 * @author Oleg Kurbatov &lt;okurbatov@objectstyle.com&gt;
 */
@RestController
@RequestMapping("/isochrone")
public class IsochroneController {

    private final static Logger LOG = LoggerFactory.getLogger(IsochroneController.class);

    private final IsochroneDAO dao;
    private final ExecutorService executor;
    private final IsochroneCalculationService calculationService;
    private final Gson gson = new Gson();
    private final int isochroneIntervalSeconds;
    private final int isochroneTimeLimitSeconds;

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

    @Async
    @GetMapping(value = "{id}/{zoom}/{x}/{y}", produces = "application/vnd.mapbox-vector-tile")
    @Operation(summary = "Returns an isochrone tile by isochrone id, tile zoom, x and y")
    public Future<ResponseEntity<byte[]>> getTileById(
        @Parameter(description = "String representation of UUID") @PathVariable("id") String id,
        @Parameter(description = "Zoom") @PathVariable("zoom") Integer zoom,
        @Parameter(description = "x") @PathVariable("x") Integer x,
        @Parameter(description = "y") @PathVariable("y") Integer y
    ) {
        return CompletableFuture.supplyAsync(() -> dao.getTileById(id, zoom, x, y), executor)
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
                        LOG.warn("getTileById: Internal Server Error: {}", e.getMessage(), e);
                        throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, null, e);
                    }
                }
            })
            .thenApply(it -> ResponseEntity.ok().cacheControl(CacheControl.maxAge(3600, TimeUnit.SECONDS)).body(it.getData()));
    }

    @Async
    @GetMapping(value = "population/{id}", produces = org.springframework.http.MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Returns an isochrone population by isochrone id")
    public Future<ResponseEntity<Map<String, Map<String, Integer>>>> getPopulation(
        @Parameter(description = "String representation of UUID") @PathVariable("id") String id
    ) {
        return calculationService.calculatePopulation(id)
            .whenComplete((r, e) -> {
                if (e == null) {
                    if (r == null) {
                        throw new ResponseStatusException(HttpStatus.NO_CONTENT);
                    }
                } else {
                    LOG.error(e.getMessage(), e);
                    if (e.getCause() instanceof IllegalArgumentException) {
                        throw new ResponseStatusException(HttpStatus.NOT_FOUND);
                    } else {
                        LOG.warn("/population: Internal Server Error: {}", e.getMessage(), e);
                        throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, null, e);
                    }
                }
            })
            .thenApply(it -> ResponseEntity.ok().cacheControl(CacheControl.maxAge(3600, TimeUnit.SECONDS)).body(it));
    }

    @GetMapping(value = "configuration", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Returns isochrone configuration parameters")
    public String getIsochroneConfig() {
        JsonObject result = new JsonObject();
        result.addProperty("min_value", 0);
        result.addProperty("step_size", isochroneIntervalSeconds / 60);
        result.addProperty("max_value", isochroneTimeLimitSeconds / 60);

        return gson.toJson(result);
    }

}
