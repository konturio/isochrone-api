package io.kontur.isochrone.dao;

import io.kontur.isochrone.domain.Isochrone;
import io.kontur.isochrone.domain.IsochroneArea;
import io.kontur.isochrone.domain.enums.IsochroneProfile;
import io.kontur.isochrone.domain.Tile;
import io.kontur.isochrone.domain.mapper.IsochroneMapper;
import io.kontur.isochrone.dto.IsochroneVoronoiDTO;
import io.kontur.isochrone.utils.Encoding;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.DependsOn;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * Data access object for isochrone-related data.
 */
@Component
@DependsOn("isochroneApiSettingsFactory")
public class IsochroneDAO {

    private static final Logger LOG = LoggerFactory.getLogger(IsochroneDAO.class);
    private final IsochroneMapper mapper;
    private final Integer isochroneTimeLimitSeconds;
    private final Integer isochroneIntervalSeconds;
    private final SqlSessionFactory sessionFactory;

    public IsochroneDAO(SqlSessionFactory sessionFactory,
                        IsochroneMapper mapper,
                        @Qualifier("isochroneTimeLimitSeconds") Integer isochroneTimeLimitSeconds,
                        @Qualifier("isochroneIntervalSeconds") Integer isochroneIntervalSeconds) {
        this.mapper = mapper;
        this.sessionFactory = sessionFactory;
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
    public Optional<Isochrone> getByParams(String points, String shape, boolean reversed,
                                           IsochroneProfile isochroneProfile) {
        if (StringUtils.isNotBlank(points)) {
            return Optional.ofNullable(mapper.getByParams(Encoding.encodeSql(points), Encoding.encodeSql(shape),
                    reversed, isochroneProfile));
        }
        return Optional.empty();
    }

    /**
     * Creates a new isochrone or returns an existing one by geometry
     *
     * @param points geometry, shape geometry
     * @return created isochrone
     */
    public Isochrone createOrGetByParams(String points, String shape, boolean reversed,
                                         IsochroneProfile isochroneProfile) {
        mapper.createIfNotExists(Encoding.encodeSql(points), Encoding.encodeSql(shape),
                reversed, isochroneProfile);
        return getByParams(Encoding.encodeSql(points), Encoding.encodeSql(shape),
                reversed, isochroneProfile).get();
    }

    /**
     * Starts isochrone calculation
     *
     * @param isochrone isochrone to calculate
     */
    public void calculateIsochrone(Isochrone isochrone) {
        //calculation is done in transaction
        try (SqlSession session = sessionFactory.openSession()) {
            IsochroneMapper isochroneMapper = session.getMapper(IsochroneMapper.class);

            Isochrone forUpdate = isochroneMapper.getForUpdate(isochrone.getId());
            if (forUpdate != null && !forUpdate.isCalculated()) {
                //part1: calculate isochrone_areas
                LOG.info("Isochrone calculation is started. '{}'", isochrone.getId());
                long start = System.currentTimeMillis();
                int rows = isochroneMapper.calculateIsochrones(forUpdate.getId(), isochroneTimeLimitSeconds,
                    isochroneIntervalSeconds);

                //part2: calculate isochrone_voronoi
                long voronoiStart = System.currentTimeMillis();
                LOG.info("Isochrone Voronoi polygons calc is started: '{}'", isochrone.getId());
                isochroneMapper.generateVoronoiPolygons(forUpdate.getId());
                LOG.info("Isochrone Voronoi polygons calc is finished: '{}', took {} ms", isochrone.getId(),
                    System.currentTimeMillis() - voronoiStart);
                isochroneMapper.markIsochroneCalculated(forUpdate.getId());
                session.commit();
                LOG.info("Isochrone calculation is done. '{}' {} ms, inserted {} rows into isochrone_areas",
                    isochrone.getId(), System.currentTimeMillis() - start, rows);

                if (rows == 0) { //session is always committed - so that point is marked as calculated hence not picked up again
                    throw new RuntimeException("calculateIsochrones generated 0 rows! isochrone.id: " + isochrone.getId());
                }
            } else {
                session.commit();
            }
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
