package io.kontur.isochrone.dao;

import io.kontur.isochrone.domain.CalculationQueueEntity;
import io.kontur.isochrone.domain.SpanningTreeEdge;
import io.kontur.isochrone.domain.UserPoint;
import io.kontur.isochrone.domain.mapper.UserPointMapper;
import io.kontur.isochrone.utils.Encoding;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionManager;
import org.locationtech.jts.geom.Point;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

/**
 * Data access object for user points and spanning trees generation.
 */
public class UserPointDAO {

    private static final Logger LOG = LoggerFactory.getLogger(UserPointDAO.class);

    private final UserPointMapper mapper;
    private final Integer isochroneTimeLimitSeconds;
    private final SqlSessionManager sessionManager;

    public UserPointDAO(SqlSessionManager sessionManager, Integer isochroneTimeLimitSeconds) {
        this.mapper = sessionManager.getMapper(UserPointMapper.class);
        this.isochroneTimeLimitSeconds = isochroneTimeLimitSeconds;
        this.sessionManager = sessionManager;
    }

    public UserPoint getOrCreateUserPoint(Point geometry) {
        if (geometry == null) {
            return null;
        }
        UserPoint userPoint = mapper.getByGeometry(Encoding.encodeSql(geometry.toText()));
        if (userPoint == null) {
            userPoint = create(geometry.toText());
        }
        return userPoint;
    }

    public void generateSpanningTree(UserPoint point) {
        LOG.info("Start walking time tree generation. Point: {}", point.getGeom());
        long start = new Date().getTime();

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
        long finish = new Date().getTime();
        LOG.info("Walking time tree generation has been finished in {} ms. Point: {}", finish - start, point.getGeom());
    }

    public byte[] generateWKB(String point) {
        if (StringUtils.isBlank(point)) {
            return null;
        }
        return (byte[]) mapper.generateWKB(Encoding.encodeSql(point));
    }

    public void fillSpanningTreeCalculationQueue(UserPoint point, Integer tolerance) {
        mapper.fillSpanningTreeCalculationQueue(point.getId(), tolerance);
    }

    public Map<String, CalculationQueueEntity> getPointsToCalculateFromQueue(UserPoint point) {
        return mapper.getPointsToCalculateFromQueue(point.getId());
    }

    private UserPoint create(String geometry) {
        UserPoint userPoint = new UserPoint();
        userPoint.setGeom(Encoding.encodeSql(geometry));
        mapper.create(userPoint);
        return userPoint;
    }

    public void addSpanningTreeEdges(List<SpanningTreeEdge> treeEdges) {
        mapper.addSpanningTreeEdges(treeEdges);
    }

    public boolean removeRoadSegmentFromQueue(Point startPoint, Point endPoint, UUID userPointId) {
        return mapper.removeRoadSegmentGeometryFromQueue(startPoint.toText(), endPoint.toText(), userPointId) > 0;
    }

    public void removeRoadSegmentFromQueue(Collection<CalculationQueueEntity> segments, UUID userPointId) {
        mapper.removeRoadSegmentFromQueue(segments, userPointId);
    }
}
