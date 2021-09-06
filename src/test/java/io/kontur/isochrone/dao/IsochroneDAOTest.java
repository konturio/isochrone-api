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

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class IsochroneDAOTest {

    @Test
    public void createTest() {
        SqlSessionManager sessionManager = mock(SqlSessionManager.class);
        IsochroneMapper mapper = mock(IsochroneMapper.class);
        when(sessionManager.getMapper(IsochroneMapper.class)).thenReturn(mapper);

        Isochrone expected = new Isochrone();
        expected.setShape("POLYGON((34.49 34.1,36.8 34.1,36.8 33.37,34.49 33.37,34.49 34.1))");
        expected.setPoints("POLYGON((34.54 32.19,35.06 32.19,35.06 31.96,34.54 31.96,34.54 32.19))");
        expected.setId(UUID.randomUUID());
        expected.setCalculated(false);

        IsochroneDAO dao = new IsochroneDAO(sessionManager, mapper, 7200, 300);

        IsochroneDTO dto = new IsochroneDTO();
        dto.setShape("POLYGON((34.49 34.1,36.8 34.1,36.8 33.37,34.49 33.37,34.49 34.1))");
        dto.setPoints("POLYGON((34.54 32.19,35.06 32.19,35.06 31.96,34.54 31.96,34.54 32.19))");

        when(mapper.getByGeometries(any(), any())).thenReturn(expected);
        Isochrone isochrone = dao.createOrGetByGeometries(dto.getPoints(), dto.getShape());
        assertEquals(dto.getShape(), isochrone.getShape());
        assertEquals(dto.getPoints(), isochrone.getPoints());
        assertFalse(isochrone.isCalculated());
        Mockito.verify(mapper, times(1)).createIfNotExists(
            Encoding.encodeSql(isochrone.getPoints()), Encoding.encodeSql(isochrone.getShape()));
        Mockito.verify(mapper, times(1)).getByGeometries(
            Encoding.encodeSql(isochrone.getPoints()), Encoding.encodeSql(isochrone.getShape()));
    }

    @Test
    public void getByIdTest() {
        UUID id = UUID.randomUUID();
        Isochrone expected = new Isochrone();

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

        Isochrone expected = new Isochrone();

        IsochroneMapper mapper = mock(IsochroneMapper.class);
        when(mapper.getByGeometries(points, shape)).thenReturn(expected);
        SqlSessionManager sessionManager = mock(SqlSessionManager.class);
        when(sessionManager.getMapper(IsochroneMapper.class)).thenReturn(mapper);

        IsochroneDAO dao = new IsochroneDAO(sessionManager, mapper, 7200, 300);

        Optional<Isochrone> actual = dao.getByGeometries(points, shape);
        assertTrue(actual.isPresent());
        assertEquals(expected, actual.get());
        Mockito.verify(mapper, times(1)).getByGeometries(points, shape);
    }

    @Test
    public void calculateIsochroneTest() throws InterruptedException {
        Isochrone isochrone = new Isochrone();
        isochrone.setId(UUID.randomUUID());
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