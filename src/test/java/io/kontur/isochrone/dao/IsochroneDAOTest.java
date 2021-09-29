package io.kontur.isochrone.dao;

import io.kontur.isochrone.domain.Isochrone;
import io.kontur.isochrone.domain.mapper.IsochroneMapper;
import io.kontur.isochrone.dto.IsochroneDTO;
import io.kontur.isochrone.utils.Encoding;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Optional;
import java.util.UUID;

import static io.kontur.isochrone.domain.enums.OsrmProfile.FOOT;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class IsochroneDAOTest { //todo check all params in verify()

    @Test
    public void createTest() {
        SqlSessionManager sessionManager = mock(SqlSessionManager.class);
        IsochroneMapper mapper = mock(IsochroneMapper.class);
        when(sessionManager.getMapper(IsochroneMapper.class)).thenReturn(mapper);

        Isochrone expected = new Isochrone(UUID.randomUUID(), false, FOOT, 20);
        expected.setShape("POLYGON((34.49 34.1,36.8 34.1,36.8 33.37,34.49 33.37,34.49 34.1))");
        expected.setPoints("POLYGON((34.54 32.19,35.06 32.19,35.06 31.96,34.54 31.96,34.54 32.19))");
        expected.setCalculated(false);

        IsochroneDAO dao = new IsochroneDAO(sessionManager, mapper, 7200, 300);

        IsochroneDTO dto = new IsochroneDTO();
        dto.setMinutes(20);
        dto.setShape("POLYGON((34.49 34.1,36.8 34.1,36.8 33.37,34.49 33.37,34.49 34.1))");
        dto.setPoints("POLYGON((34.54 32.19,35.06 32.19,35.06 31.96,34.54 31.96,34.54 32.19))");

        when(mapper.getByParams(any(), any(), anyBoolean(), any(), anyInt())).thenReturn(expected);
        Isochrone isochrone = dao.createOrGetByParams(dto.getPoints(), dto.getShape(), false, FOOT, 20);
        assertEquals(dto.getShape(), isochrone.getShape());
        assertEquals(dto.getPoints(), isochrone.getPoints());
        assertFalse(isochrone.isCalculated());
        Mockito.verify(mapper, times(1)).createIfNotExists(
            Encoding.encodeSql(isochrone.getPoints()), Encoding.encodeSql(isochrone.getShape()),
                false, FOOT, 20);
        Mockito.verify(mapper, times(1)).getByParams(
            Encoding.encodeSql(isochrone.getPoints()), Encoding.encodeSql(isochrone.getShape()),
                false, FOOT, 20);
    }

    @Test
    public void getByIdTest() {
        UUID id = UUID.randomUUID();
        Isochrone expected = new Isochrone(id, false, FOOT, 20);

        IsochroneMapper mapper = mock(IsochroneMapper.class);
        when(mapper.getById(id)).thenReturn(expected);
        SqlSessionManager sessionManager = mock(SqlSessionManager.class);
        when(sessionManager.getMapper(IsochroneMapper.class)).thenReturn(mapper);
        IsochroneDAO dao = new IsochroneDAO(sessionManager, mapper, 7200, 300);

        Optional<Isochrone> actual = dao.getById(id);
        assertTrue(actual.isPresent());
        assertEquals(expected, actual.get());
        Mockito.verify(mapper, times(1)).getById(id);
    }

    @Test
    public void getByGeometryTest() {
        String shape = "POLYGON((34.49 34.1,36.8 34.1,36.8 33.37,34.49 33.37,34.49 34.1))";
        String points = "POLYGON((34.54 32.19,35.06 32.19,35.06 31.96,34.54 31.96,34.54 32.19))";

        Isochrone expected = new Isochrone(UUID.randomUUID(), false, FOOT, 20);

        IsochroneMapper mapper = mock(IsochroneMapper.class);
        when(mapper.getByParams(eq(points), eq(shape), anyBoolean(), any(), anyInt())).thenReturn(expected);
        SqlSessionManager sessionManager = mock(SqlSessionManager.class);
        when(sessionManager.getMapper(IsochroneMapper.class)).thenReturn(mapper);

        IsochroneDAO dao = new IsochroneDAO(sessionManager, mapper, 7200, 300);

        Optional<Isochrone> actual = dao.getByParams(points, shape, false, FOOT, 20);
        assertTrue(actual.isPresent());
        assertEquals(expected, actual.get());
        Mockito.verify(mapper, times(1)).getByParams(points, shape, false, FOOT, 20);
    }

    @Test
    public void calculateIsochroneTest() throws InterruptedException {
        Isochrone isochrone = new Isochrone(UUID.randomUUID(), false, FOOT, 20);
        IsochroneMapper mapper = mock(IsochroneMapper.class);
        when(mapper.getForUpdate(isochrone.getId())).thenReturn(isochrone);
        SqlSessionManager sessionManager = mock(SqlSessionManager.class);
        when(sessionManager.getMapper(IsochroneMapper.class)).thenReturn(mapper);
        SqlSession sqlSession = mock(SqlSession.class);
        when(sqlSession.getMapper(IsochroneMapper.class)).thenReturn(mapper);
        when(sessionManager.openSession()).thenReturn(sqlSession);

        IsochroneDAO dao = new IsochroneDAO(sessionManager, mapper, 7200, 300);
        dao.calculateIsochrone(isochrone);
        Thread.sleep(100);
        Mockito.verify(sessionManager, times(1)).openSession();
        Mockito.verify(sqlSession, times(1)).getMapper(IsochroneMapper.class);
        Mockito.verify(sqlSession, times(1)).commit();
        Mockito.verify(mapper, times(1)).calculateIsochrones(isochrone.getId(), 7200, 300);
        Mockito.verify(mapper, times(1)).markIsochroneCalculated(isochrone.getId());
        Mockito.verify(mapper, times(1)).generateVoronoiPolygons(isochrone.getId());
        Mockito.verify(mapper, times(1)).getForUpdate(isochrone.getId());
    }
}