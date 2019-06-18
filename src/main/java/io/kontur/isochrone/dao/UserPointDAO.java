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

    private final Logger LOG = LoggerFactory.getLogger(UserPointDAO.class);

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
    public UserPoint create(String geometry) {
        if (StringUtils.isBlank(geometry)) {
            return null;
        }
        try {
            UserPoint userPoint = new UserPoint();
            userPoint.setGeom(Encoding.encodeSql(geometry));
            mapper.create(userPoint);
            return userPoint;
        } catch (Exception e) {
            LOG.error(e.getMessage(), e);
            throw e;
        }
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
        if (userPoint != null) {
            //point exists, so calculation either started or done.
            return;
        }
        UserPoint point = create(geometry);
        generateTree(point);
    }

    @Transactional
    private void generateTree(UserPoint point) {
        try {
            mapper.generateSpanningTree(point.getId());
            mapper.markPointCalculated(point.getId());
        } catch (Exception e) {
            LOG.error(e.getMessage(), e);
            throw e;
        }
    }

    public byte[] generateWKB(String point) {
        if (StringUtils.isBlank(point)) {
            return null;
        }
        try {
            return (byte[]) mapper.generateWKB(Encoding.encodeSql(point));
        } catch (Exception e) {
            LOG.error(e.getMessage(), e);
            throw e;
        }
    }
}
