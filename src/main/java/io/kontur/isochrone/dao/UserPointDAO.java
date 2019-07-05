package io.kontur.isochrone.dao;

import io.kontur.isochrone.domain.UserPoint;
import io.kontur.isochrone.domain.mapper.UserPointMapper;
import io.kontur.isochrone.utils.Encoding;
import org.apache.commons.lang3.StringUtils;
import org.mybatis.guice.transactional.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.inject.Inject;

/**
 * Data access object for user points and spanning trees generation.
 */
public class UserPointDAO {

    private final UserPointMapper mapper;

    @Inject
    public UserPointDAO(UserPointMapper mapper) {
        this.mapper = mapper;
    }

    /**
     * Creates new user point
     *
     * @param geometry geometry in WKT format
     * @return point
     */
    @Transactional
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

    @Transactional
    private void generateTree(UserPoint point) {
        //lock point for update. If point is not returned, then it is already locked by other process.
        UserPoint pointForUpdate = mapper.getForUpdate(point.getId());
        if (pointForUpdate != null && !pointForUpdate.isCalculated()) {
            mapper.generateSpanningTree(pointForUpdate.getId());
            mapper.markPointCalculated(pointForUpdate.getId());
        }
    }

    public byte[] generateWKB(String point) {
        if (StringUtils.isBlank(point)) {
            return null;
        }
        return (byte[]) mapper.generateWKB(Encoding.encodeSql(point));
    }
}
