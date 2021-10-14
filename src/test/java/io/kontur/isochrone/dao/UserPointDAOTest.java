package io.kontur.isochrone.dao;

import io.kontur.isochrone.domain.UserPoint;
import io.kontur.isochrone.domain.mapper.UserPointMapper;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.UUID;

import static io.kontur.isochrone.domain.enums.IsochroneProfile.CAR;
import static io.kontur.isochrone.domain.enums.IsochroneProfile.FOOT;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.*;

public class UserPointDAOTest {

    @Test
    public void existingPointCalculatedTest() {
        UserPoint userPoint = new UserPoint(UUID.randomUUID(), false, FOOT, "POINT(0 1)");
        userPoint.setCalculated(true);

        UserPointMapper mapper = mock(UserPointMapper.class);
        when(mapper.getByParams(eq(userPoint.getGeom()), any(), anyBoolean())).thenReturn(userPoint);
        when(mapper.getForUpdate(any())).thenReturn(userPoint);
        when(mapper.generateSpanningTreeOsrm(any(), anyInt(), anyDouble(), anyBoolean(), any())).thenReturn(1);
        when(mapper.generateSpanningTree(any(), anyInt(), anyDouble(), anyBoolean())).thenReturn(1);
        when(mapper.createOrGetByParams(anyString(), any(), anyBoolean())).thenReturn(0);

        SqlSessionManager sessionManager = mock(SqlSessionManager.class);
        when(sessionManager.getMapper(UserPointMapper.class)).thenReturn(mapper);
        SqlSession sqlSession = mock(SqlSession.class);
        when(sqlSession.getMapper(UserPointMapper.class)).thenReturn(mapper);
        when(sessionManager.openSession()).thenReturn(sqlSession);

        UserPointDAO userPointDAO = new UserPointDAO(sessionManager, mapper, 7200);
        userPointDAO.generateSpanningTree(userPoint.getGeom(), userPoint.getIsochroneProfile(),
                userPoint.isReversed());

        Mockito.verify(sessionManager, times(1)).openSession();
        Mockito.verify(sqlSession, times(1)).getMapper(UserPointMapper.class);
        Mockito.verify(sqlSession, times(1)).commit();
        Mockito.verify(mapper, times(1)).createOrGetByParams(any(), any(), anyBoolean());
        Mockito.verify(mapper, times(1)).getByParams(any(), any(), anyBoolean());
        //dont recalculate
        Mockito.verify(mapper, times(0)).generateSpanningTreeOsrm(eq(userPoint.getId()), anyInt(),
                anyDouble(),
                anyBoolean(), any());
        //dont recalculate
        Mockito.verify(mapper, times(0)).generateSpanningTree(eq(userPoint.getId()), anyInt(),
            anyDouble(),
            anyBoolean());
        Mockito.verify(mapper, times(0)).markPointCalculated(userPoint.getId());
        Mockito.verify(mapper, times(1)).getForUpdate(any());
    }

    @Test
    public void existingPointNotYetCalculatedTest() {
        UserPoint userPoint = new UserPoint(UUID.randomUUID(), false, FOOT,  "POINT(0 1)");
        userPoint.setCalculated(false);

        UserPointMapper mapper = mock(UserPointMapper.class);
        when(mapper.getByParams(eq(userPoint.getGeom()), any(), anyBoolean())).thenReturn(userPoint);
        when(mapper.getForUpdate(any())).thenReturn(userPoint);
        when(mapper.generateSpanningTree(any(), anyInt(), anyDouble(), anyBoolean())).thenReturn(1);
        when(mapper.generateSpanningTreeOsrm(any(), anyInt(), anyDouble(), anyBoolean(), any())).thenReturn(1);
        when(mapper.createOrGetByParams(anyString(), any(), anyBoolean())).thenReturn(0);

        //prepare session
        SqlSessionManager sessionManager = mock(SqlSessionManager.class);
        when(sessionManager.getMapper(UserPointMapper.class)).thenReturn(mapper);
        SqlSession sqlSession = mock(SqlSession.class);
        when(sqlSession.getMapper(UserPointMapper.class)).thenReturn(mapper);
        when(sessionManager.openSession()).thenReturn(sqlSession);

        UserPointDAO userPointDAO = new UserPointDAO(sessionManager, mapper, 7200);
        userPointDAO.generateSpanningTree(userPoint.getGeom(), userPoint.getIsochroneProfile(),
                userPoint.isReversed());

        //check whether calculation was done in transaction
        Mockito.verify(sessionManager, times(1)).openSession();
        Mockito.verify(sqlSession, times(1)).getMapper(UserPointMapper.class);
        Mockito.verify(sqlSession, times(1)).commit();
        Mockito.verify(mapper, times(1)).createOrGetByParams(any(), any(), anyBoolean());
        Mockito.verify(mapper, times(1)).getByParams(any(), any(), anyBoolean());
        //dont use OSRM function for walking
        Mockito.verify(mapper, times(0)).generateSpanningTreeOsrm(eq(userPoint.getId()), anyInt(),
                anyDouble(),
                anyBoolean(), any());
        //use plain PGR function instead
        Mockito.verify(mapper, times(1)).generateSpanningTree(eq(userPoint.getId()), anyInt(),
                anyDouble(),
                anyBoolean());
        Mockito.verify(mapper, times(1)).markPointCalculated(userPoint.getId());
        Mockito.verify(mapper, times(1)).getForUpdate(any());
    }

    @Test
    public void calculateNewPointTest() {
        String point = "POINT(0 1)";
        UserPoint userPoint = new UserPoint(UUID.randomUUID(), false, FOOT, "POINT(0 1)");

        UserPointMapper mapper = mock(UserPointMapper.class);
        when(mapper.getByParams(eq(point), any(), anyBoolean())).thenReturn(userPoint); //point is always inserted before querying
        when(mapper.getForUpdate(any())).thenReturn(userPoint);
        when(mapper.generateSpanningTreeOsrm(any(), anyInt(), anyDouble(), anyBoolean(), any())).thenReturn(1);
        when(mapper.generateSpanningTree(any(), anyInt(), anyDouble(), anyBoolean())).thenReturn(1);
        when(mapper.createOrGetByParams(anyString(), any(), anyBoolean())).thenReturn(1);

        //prepare session
        SqlSessionManager sessionManager = mock(SqlSessionManager.class);
        when(sessionManager.getMapper(UserPointMapper.class)).thenReturn(mapper);
        SqlSession sqlSession = mock(SqlSession.class);
        when(sqlSession.getMapper(UserPointMapper.class)).thenReturn(mapper);
        when(sessionManager.openSession()).thenReturn(sqlSession);

        UserPointDAO userPointDAO = new UserPointDAO(sessionManager, mapper, 7200);
        userPointDAO.generateSpanningTree(userPoint.getGeom(), userPoint.getIsochroneProfile(),
                userPoint.isReversed());

        //check whether calculation was done in transaction
        Mockito.verify(sessionManager, times(1)).openSession();
        Mockito.verify(sqlSession, times(1)).getMapper(UserPointMapper.class);
        Mockito.verify(sqlSession, times(1)).commit();
        Mockito.verify(mapper, times(1)).createOrGetByParams(any(), any(), anyBoolean());
        Mockito.verify(mapper, times(1)).getByParams(any(), any(), anyBoolean());
        //dont use OSRM function for walking
        Mockito.verify(mapper, times(0)).generateSpanningTreeOsrm(any(), anyInt(),
                anyDouble(),
                anyBoolean(), any());
        //use plain PGR function instead
        Mockito.verify(mapper, times(1)).generateSpanningTree(eq(userPoint.getId()), anyInt(),
            anyDouble(),
            anyBoolean());
        Mockito.verify(mapper, times(1)).markPointCalculated(any());
        Mockito.verify(mapper, times(1)).getForUpdate(any());
    }

    @Test
    public void calculateNewPointOsrmTest() {
        String point = "POINT(0 1)";
        UserPoint userPoint = new UserPoint(UUID.randomUUID(), false, CAR, "POINT(0 1)");

        UserPointMapper mapper = mock(UserPointMapper.class);
        when(mapper.getByParams(eq(point), any(), anyBoolean())).thenReturn(userPoint); //point is always inserted before querying
        when(mapper.getForUpdate(any())).thenReturn(userPoint);
        when(mapper.generateSpanningTreeOsrm(any(), anyInt(), anyDouble(), anyBoolean(), any())).thenReturn(1);
        when(mapper.generateSpanningTree(any(), anyInt(), anyDouble(), anyBoolean())).thenReturn(1);
        when(mapper.createOrGetByParams(anyString(), any(), anyBoolean())).thenReturn(1);

        //prepare session
        SqlSessionManager sessionManager = mock(SqlSessionManager.class);
        when(sessionManager.getMapper(UserPointMapper.class)).thenReturn(mapper);
        SqlSession sqlSession = mock(SqlSession.class);
        when(sqlSession.getMapper(UserPointMapper.class)).thenReturn(mapper);
        when(sessionManager.openSession()).thenReturn(sqlSession);

        UserPointDAO userPointDAO = new UserPointDAO(sessionManager, mapper, 7200);
        userPointDAO.generateSpanningTree(userPoint.getGeom(), userPoint.getIsochroneProfile(),
                userPoint.isReversed());

        //check whether calculation was done in transaction
        Mockito.verify(sessionManager, times(1)).openSession();
        Mockito.verify(sqlSession, times(1)).getMapper(UserPointMapper.class);
        Mockito.verify(sqlSession, times(1)).commit();
        Mockito.verify(mapper, times(1)).createOrGetByParams(any(), any(), anyBoolean());
        Mockito.verify(mapper, times(1)).getByParams(any(), any(), anyBoolean());
        //use OSRM function for driving
        Mockito.verify(mapper, times(1)).generateSpanningTreeOsrm(any(), anyInt(),
                anyDouble(),
                anyBoolean(), any());
        //dont use plain PGR function instead
        Mockito.verify(mapper, times(0)).generateSpanningTree(eq(userPoint.getId()), anyInt(),
            anyDouble(),
            anyBoolean());
        Mockito.verify(mapper, times(1)).markPointCalculated(any());
        Mockito.verify(mapper, times(1)).getForUpdate(any());
    }
}