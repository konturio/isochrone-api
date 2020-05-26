package io.kontur.isochrone.dao;

import io.kontur.isochrone.domain.Isochrone;
import io.kontur.isochrone.domain.IsochroneArea;
import io.kontur.isochrone.domain.Tile;
import io.kontur.isochrone.domain.mapper.IsochroneMapper;
import io.kontur.isochrone.dto.IsochroneDTO;
import io.kontur.isochrone.dto.IsochroneVoronoiDTO;
import io.kontur.isochrone.utils.Encoding;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

/**
 * Data access object for isochrone-related data.
 */
public class IsochroneDAO {

    private static final Logger LOG = LoggerFactory.getLogger(IsochroneDAO.class);
    private final IsochroneMapper mapper;
    private final Integer isochroneTimeLimitSeconds;
    private final Integer isochroneIntervalSeconds;

    private final SqlSessionManager sessionManager;

    public IsochroneDAO(SqlSessionManager sessionManager, Integer isochroneTimeLimitSeconds,
                        Integer isochroneIntervalSeconds) {
        this.mapper = sessionManager.getMapper(IsochroneMapper.class);
        this.sessionManager = sessionManager;
        this.isochroneTimeLimitSeconds = isochroneTimeLimitSeconds;
        this.isochroneIntervalSeconds = isochroneIntervalSeconds;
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
        isochrone.setCalculationMode(isochroneDTO.getMode());
        isochrone.setDirection(isochroneDTO.getDirection());
        mapper.create(isochrone);
        return isochrone;
    }

    /**
     * Starts isochrone calculation
     *
     * @param isochrone isochrone to calculate
     */
    public void calculateIsochrone(Isochrone isochrone) {
        //calculation is done in transaction
        try (SqlSession session = sessionManager.openSession()) {
            IsochroneMapper isochroneMapper = session.getMapper(IsochroneMapper.class);

            Isochrone forUpdate = isochroneMapper.getForUpdate(isochrone.getId());
            if (forUpdate != null && !forUpdate.isCalculated()) {
                long start = new Date().getTime();
                isochroneMapper.calculateIsochrones(forUpdate.getId(), isochroneTimeLimitSeconds,
                        isochroneIntervalSeconds);
                LOG.info("Isochrone calculation is done. '{}' {} ms", isochrone.getId(), new Date().getTime() - start);
                isochroneMapper.generateVoronoiPolygons(forUpdate.getId());
                LOG.info("Voronoi calculation is done. '{}' {} ms", isochrone.getId(), new Date().getTime() - start);
                isochroneMapper.markIsochroneCalculated(forUpdate.getId());
                long finish = new Date().getTime();
                LOG.info("Isochrone has been fully calculated. '{}' {} ms", isochrone.getId(), finish - start);
            }
            session.commit();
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
