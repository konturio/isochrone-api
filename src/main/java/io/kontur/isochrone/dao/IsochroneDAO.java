package io.kontur.isochrone.dao;

import io.kontur.isochrone.domain.Isochrone;
import io.kontur.isochrone.domain.Tile;
import io.kontur.isochrone.domain.mapper.IsochroneMapper;
import io.kontur.isochrone.dto.IsochroneDTO;
import org.apache.commons.lang3.StringUtils;
import org.mybatis.guice.transactional.Transactional;

import javax.inject.Inject;
import java.util.Optional;
import java.util.UUID;

/**
 * Data access object for isochrone-related data.
 *
 * @author Oleg Kurbatov &lt;okurbatov@objectstyle.com&gt;
 */
@Transactional
public class IsochroneDAO {

    private final IsochroneMapper mapper;

    @Inject
    public IsochroneDAO(IsochroneMapper mapper) {
        this.mapper = mapper;
    }


    public Isochrone getOrCreate(Isochrone isochrone) {
        if (isochrone.getId() != null) {
            //TODO add Isochrone update

            Isochrone existingIsochrone = mapper.getById(isochrone.getId());
            if (existingIsochrone != null) {
                return existingIsochrone;
            }
        }
        Isochrone existingIsochrone = mapper.getByGeometries(isochrone.getPoints(), isochrone.getShape());
        if (existingIsochrone != null) {
            return existingIsochrone;
        }
        if (isochrone.getId() == null) {
            mapper.create(isochrone);
            isochrone.setNew(true); //newly created isochrones should be calculated
        }
        return isochrone;
    }

    public Optional<Isochrone> getById(UUID id) {
        if (id != null) {
            return Optional.ofNullable(mapper.getById(id));
        }
        return Optional.empty();
    }

    public Optional<Isochrone> getByGeometries(String points, String shape) {
        if (StringUtils.isNotBlank(points)) {
            return Optional.ofNullable(mapper.getByGeometries(points, shape));
        }
        return Optional.empty();
    }

    public Isochrone create(IsochroneDTO isochroneDTO) {
        if (isochroneDTO.getId() == null) {
            Isochrone isochrone = new Isochrone();
            isochrone.setPoints(isochroneDTO.getPoints());
            isochrone.setShape(isochroneDTO.getShape());
            mapper.create(isochrone);
            isochrone.setNew(true); //newly created isochrones should be calculated
            return isochrone;
        } else {
            //TODO add Isochrone update
            return null;
        }
    }

    /**
     * Starts isochrone calculation
     *
     * @param isochrone isochrone to calculate
     */
    public void calculateIsochrone(Isochrone isochrone) {
        mapper.calculateIsochrones(isochrone.getId());
        mapper.markIsochroneCalculated(isochrone.getId());
    }

    /**
     * Fetches a tile in MVT format.
     *
     * @param id   id of an isochrones set
     * @param zoom zoom factor
     * @param x    index of the tile on the x axis
     * @param y    index of the tile on the y axis
     * @return tile in MVT format
     */
    public Tile getTileById(String id, Integer zoom, Integer x, Integer y) {
        return mapper.getTileById(id, zoom, x, y);
    }

}
