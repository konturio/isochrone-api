package io.kontur.isochrone.dao;

import io.kontur.isochrone.domain.enums.OsrmProfile;
import io.kontur.isochrone.domain.UserPoint;
import io.kontur.isochrone.domain.mapper.UserPointMapper;
import io.kontur.isochrone.utils.Encoding;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

/**
 * Data access object for user points and spanning trees generation.
 */
@Component
public class UserPointDAO {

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
    private UserPoint createOrGetByParams(String geometry, OsrmProfile profile, int minutes, boolean reversed) {
        mapper.createOrGetByParams(Encoding.encodeSql(geometry), profile, minutes, reversed);
        return mapper.getByParams(Encoding.encodeSql(geometry), profile, minutes, reversed);
    }

    /**
     * Starts spanning tree generation
     *
     * @param geometry POINT WKT geometry
     */
    public void generateSpanningTree(String geometry, OsrmProfile profile, int minutes, boolean reversed) {
        if (StringUtils.isBlank(geometry)) {
            return;
        }
        UserPoint userPoint = createOrGetByParams(geometry, profile, minutes, reversed);
        generateTree(userPoint);
    }

    private void generateTree(UserPoint point) {
        //calculation should be done in transaction
        try (SqlSession session = sessionFactory.openSession()) {
            UserPointMapper userPointMapper = session.getMapper(UserPointMapper.class);
            //lock point for update. If point is not returned, then it is already locked by other process.
            UserPoint pointForUpdate = userPointMapper.getForUpdate(point.getId());
            if (pointForUpdate != null && !pointForUpdate.isCalculated()) {
                userPointMapper.generateSpanningTree(pointForUpdate.getId(), pointForUpdate.getMinutes() * 60,
                        point.isReversed(), point.getOsrmProfile());
                userPointMapper.markPointCalculated(pointForUpdate.getId());
            }
            session.commit();
        }
    }

    public byte[] generateWKB(String point, boolean reversed, int minutes, OsrmProfile osrmProfile) {
        if (StringUtils.isBlank(point)) {
            return null;
        }
        return (byte[]) mapper.generateWKB(Encoding.encodeSql(point), reversed, osrmProfile, minutes);
    }
}
