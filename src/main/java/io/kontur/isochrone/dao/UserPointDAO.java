package io.kontur.isochrone.dao;

import io.kontur.isochrone.domain.UserPoint;
import io.kontur.isochrone.domain.mapper.UserPointMapper;
import io.kontur.isochrone.utils.Encoding;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionManager;

/**
 * Data access object for user points and spanning trees generation.
 */
public class UserPointDAO {

    private final UserPointMapper mapper;
    private final Integer isochroneTimeLimitSeconds;
    private final SqlSessionManager sessionManager;

    public UserPointDAO(SqlSessionManager sessionManager, Integer isochroneTimeLimitSeconds) {
        this.mapper = sessionManager.getMapper(UserPointMapper.class);
        this.isochroneTimeLimitSeconds = isochroneTimeLimitSeconds;
        this.sessionManager = sessionManager;
    }

    /**
     * Creates new user point
     *
     * @param geometry geometry in WKT format
     * @return point
     */
    private UserPoint create(String geometry) {
        UserPoint userPoint = new UserPoint();
        userPoint.setGeom(Encoding.encodeSql(geometry));
        mapper.create(userPoint);
        return userPoint;
    }

    /**
     * Starts spanning tree generation
     *
     * @param geometry POINT WKT geometry
     */
    public void generateSpanningTree(String geometry) {
        if (StringUtils.isBlank(geometry)) {
            return;
        }
        UserPoint userPoint = mapper.getByGeometry(Encoding.encodeSql(geometry));
        if (userPoint == null) {
            userPoint = create(geometry);
        }
        generateTree(userPoint);
    }

    private void generateTree(UserPoint point) {
        //calculation should be done in transaction
        try (SqlSession session = sessionManager.openSession()) {
            UserPointMapper userPointMapper = session.getMapper(UserPointMapper.class);
            //lock point for update. If point is not returned, then it is already locked by other process.
            UserPoint pointForUpdate = userPointMapper.getForUpdate(point.getId());
            if (pointForUpdate != null && !pointForUpdate.isCalculated()) {
                userPointMapper.generateSpanningTree(pointForUpdate.getId(), isochroneTimeLimitSeconds);
                userPointMapper.markPointCalculated(pointForUpdate.getId());
            }
            session.commit();
        }
    }

    public byte[] generateWKB(String point) {
        if (StringUtils.isBlank(point)) {
            return null;
        }
        return (byte[]) mapper.generateWKB(Encoding.encodeSql(point));
    }
}
