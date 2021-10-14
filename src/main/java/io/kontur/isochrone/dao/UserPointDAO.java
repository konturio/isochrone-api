package io.kontur.isochrone.dao;

import io.kontur.isochrone.domain.UserPoint;
import io.kontur.isochrone.domain.enums.IsochroneProfile;
import io.kontur.isochrone.domain.mapper.UserPointMapper;
import io.kontur.isochrone.utils.Encoding;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

/**
 * Data access object for user points and spanning trees generation.
 */
@Component
public class UserPointDAO {

    private static final Logger LOG = LoggerFactory.getLogger(UserPointDAO.class);
    private final UserPointMapper mapper;
    private final Integer isochroneTimeLimitSeconds;
    private final SqlSessionFactory sessionFactory;

    public UserPointDAO(SqlSessionFactory sessionFactory,
                        UserPointMapper mapper,
                        @Qualifier("isochroneTimeLimitSeconds") Integer isochroneTimeLimitSeconds) {
        this.sessionFactory = sessionFactory;
        this.mapper = mapper;
        this.isochroneTimeLimitSeconds = isochroneTimeLimitSeconds;
    }

    /**
     * Creates a new user point or finds an existing one by geometry
     *
     * @param geometry geometry in WKT format
     * @return point
     */
    private UserPoint createOrGetByParams(String geometry, IsochroneProfile profile, boolean reversed) {
        int inserted = mapper.createOrGetByParams(Encoding.encodeSql(geometry), profile, reversed);
        if (inserted > 0) {
            LOG.info("Inserted new user_point: geometry: {}, isochroneProfile: {}, reversed: {}", geometry, profile, reversed);
        }
        return mapper.getByParams(Encoding.encodeSql(geometry), profile, reversed);
    }

    /**
     * Starts spanning tree generation
     *
     * @param geometry POINT WKT geometry
     */
    public void generateSpanningTree(String geometry, IsochroneProfile profile, boolean reversed) {
        if (StringUtils.isBlank(geometry)) {
            return;
        }
        UserPoint userPoint = createOrGetByParams(geometry, profile, reversed);
        generateTree(userPoint);
    }

    private void generateTree(UserPoint point) {
        //calculation should be done in transaction
        try (SqlSession session = sessionFactory.openSession()) {
            UserPointMapper userPointMapper = session.getMapper(UserPointMapper.class);
            //lock point for update. If point is not returned, then it is already locked by other process.
            UserPoint pointForUpdate = userPointMapper.getForUpdate(point.getId());
            if (pointForUpdate != null && !pointForUpdate.isCalculated()) {
                int treeRows;
                long start = System.currentTimeMillis();
                if (point.getIsochroneProfile() == IsochroneProfile.FOOT) {
                    LOG.info("Generating tree for point (non-OSRM) '{}'", pointForUpdate.getId());
                    treeRows = userPointMapper.generateSpanningTree(pointForUpdate.getId(), isochroneTimeLimitSeconds,
                        point.getIsochroneProfile().getMaxSpeed(),
                        point.isReversed());
                } else {
                    LOG.info("Generating tree for point (OSRM) '{}'", pointForUpdate.getId());
                    treeRows = userPointMapper.generateSpanningTreeOsrm(pointForUpdate.getId(), isochroneTimeLimitSeconds,
                        point.getIsochroneProfile().getMaxSpeed(),
                        point.isReversed(), point.getIsochroneProfile());
                }
                userPointMapper.markPointCalculated(pointForUpdate.getId());
                long finish = System.currentTimeMillis();
                session.commit();
                LOG.info("Generated tree for point '{}', took {}ms, number of rows inserted into spanning_tree: {}",
                    pointForUpdate.getId(), finish - start, treeRows);

                if (treeRows == 0) { //session is always committed - so that point is marked as calculated hence not picked up again
                    throw new RuntimeException("generateSpanningTree generated 0 rows! user_point.id: " + point.getId());
                }
            } else {
                session.commit();
            }
        }
    }

    public byte[] getTreeWKB(String point, boolean reversed, IsochroneProfile isochroneProfile) {
        if (StringUtils.isBlank(point)) {
            return null;
        }
        return (byte[]) mapper.getTreeWKB(Encoding.encodeSql(point), reversed, isochroneProfile);
    }
}
