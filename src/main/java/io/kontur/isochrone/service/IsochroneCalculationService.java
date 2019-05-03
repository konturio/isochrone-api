package io.kontur.isochrone.service;

import io.kontur.isochrone.domain.Isochrone;
import io.kontur.isochrone.dto.IsochroneDTO;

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
}
