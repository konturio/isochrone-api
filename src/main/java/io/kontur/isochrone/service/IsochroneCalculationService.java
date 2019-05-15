package io.kontur.isochrone.service;

import io.kontur.isochrone.domain.Isochrone;
import io.kontur.isochrone.dto.IsochroneDTO;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Service which responds on obtaining, creating and calculation isochrones
 */
public interface IsochroneCalculationService {

    /**
     * Do all the magic with isochrones.
     * <br>
     * Retrieves isochrone from DB by ID if isochrone dto contains it. Otherwise retrieves isochrone by its geometry.
     * <br>
     * Creates new isochrone if nothing found. Starts calculation for newly created isochrones.
     *
     * @param isochroneDTO isochrone dto
     */
    Isochrone obtainIsochrone(IsochroneDTO isochroneDTO);

    byte[] calculateWKB(IsochroneDTO isochroneDTO);

    /**
     * Calculates population for every point for specified isochrone
     *
     * @param id isochrone id
     * @return Map where key is point coordinates and value is map with isochrone sector and population
     */
    CompletableFuture<Map<String, Map<String, Integer>>> calculatePopulation(String id);
}
