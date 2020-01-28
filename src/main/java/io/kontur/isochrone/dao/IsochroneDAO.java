package io.kontur.isochrone.dao;


import io.kontur.isochrone.config.IsochroneApiSettingsFactory;
import io.kontur.isochrone.domain.Isochrone;
import io.kontur.isochrone.domain.IsochroneArea;
import io.kontur.isochrone.domain.Tile;
import io.kontur.isochrone.domain.mapper.IsochroneMapper;
import io.kontur.isochrone.dto.IsochroneDTO;
import io.kontur.isochrone.dto.IsochroneVoronoiDTO;
import io.kontur.isochrone.utils.Encoding;
import org.apache.commons.lang3.StringUtils;
import org.mybatis.guice.transactional.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.inject.Inject;
import java.util.*;

/**
 * Data access object for isochrone-related data.
 *
 * @author Oleg Kurbatov &lt;okurbatov@objectstyle.com&gt;
 */
@Transactional
public class IsochroneDAO {

    private static final Logger LOG = LoggerFactory.getLogger(IsochroneDAO.class);
    private final IsochroneMapper mapper;
    private final IsochroneApiSettingsFactory settingsFactory;

    @Inject
    public IsochroneDAO(IsochroneMapper mapper, IsochroneApiSettingsFactory settingsFactory) {
        this.mapper = mapper;
        this.settingsFactory = settingsFactory;
    }

    /**
     * Returns isochrone by id
     *
     * @param id uuid
     * @return Isochrone
     */
    public Optional<Isochrone> getById(UUID id) {
        if (id != null) {
            return Optional.ofNullable(mapper.getById(id));
        }
        return Optional.empty();
    }

    /**
     * Returns isochrone by geometry
     *
     * @param points Point or Multipoint WKT geometry
     * @param shape  border shape
     * @return Isochrone
     */
    public Optional<Isochrone> getByGeometries(String points, String shape) {
        if (StringUtils.isNotBlank(points)) {
            return Optional.ofNullable(mapper.getByGeometries(Encoding.encodeSql(points), Encoding.encodeSql(shape)));
        }
        return Optional.empty();
    }

    /**
     * Creates new isochrone
     *
     * @param isochroneDTO isochrone dto
     * @return created isochrone
     */
    public Isochrone create(IsochroneDTO isochroneDTO) {
        Isochrone isochrone = new Isochrone();
        isochrone.setPoints(Encoding.encodeSql(isochroneDTO.getPoints()));
        isochrone.setShape(Encoding.encodeSql(isochroneDTO.getShape()));
        mapper.create(isochrone);
        return isochrone;
    }

    /**
     * Starts isochrone calculation
     *
     * @param isochrone isochrone to calculate
     */
    public void calculateIsochrone(Isochrone isochrone) {
        Isochrone forUpdate = mapper.getForUpdate(isochrone.getId());
        if (forUpdate != null && !forUpdate.isCalculated()) {
            long start = new Date().getTime();
            mapper.calculateIsochrones(forUpdate.getId(),
                    settingsFactory.getIsochroneTimeLimitSeconds(),
                    settingsFactory.getIsochroneIntervalSeconds());
            mapper.generateVoronoiPolygons(forUpdate.getId());
            mapper.markIsochroneCalculated(forUpdate.getId());
            long finish =  new Date().getTime();
            LOG.info("Isochrone calculation is done. '{}' {} ms", isochrone.getId(), finish - start);
        }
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

    /**
     * Returns not calculated isochrones
     *
     * @return selected isochrone objects
     */
    public List<Isochrone> getNotCalculated() {
        return mapper.getNotCalculated();
    }

    /**
     * Calculates intersection between voronoi and isochrone areas
     *
     * @param id isochrone id
     */
    public List<IsochroneVoronoiDTO> getVoronoiIsochrone(UUID id) {
        if (id == null) {
            return new ArrayList<>();
        }
        return mapper.getVoronoiIsochrone(id);
    }

    public List<IsochroneArea> getIsochroneAreas(UUID id) {
        if (id == null) {
            return new ArrayList<>();
        }
        return mapper.getAreasById(id);
    }
}
