package io.kontur.isochrone.dao;

import io.kontur.isochrone.config.IsochroneApiSettingsFactory;
import io.kontur.isochrone.domain.Isochrone;
import io.kontur.isochrone.domain.mapper.IsochroneMapper;
import io.kontur.isochrone.dto.IsochroneDTO;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Optional;
import java.util.UUID;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class IsochroneDAOTest {

    @Test
    public void createTest() {
        IsochroneMapper mapper = mock(IsochroneMapper.class);
        IsochroneDAO dao = new IsochroneDAO(mapper, new IsochroneApiSettingsFactory());

        IsochroneDTO dto = new IsochroneDTO();
        dto.setShape("POLYGON((34.49 34.1,36.8 34.1,36.8 33.37,34.49 33.37,34.49 34.1))");
        dto.setPoints("POLYGON((34.54 32.19,35.06 32.19,35.06 31.96,34.54 31.96,34.54 32.19))");

        Isochrone isochrone = dao.create(dto);
        assertEquals(dto.getShape(), isochrone.getShape());
        assertEquals(dto.getPoints(), isochrone.getPoints());
        assertFalse(isochrone.isCalculated());
        Mockito.verify(mapper, times(1)).create(isochrone);
    }

    @Test
    public void getByIdTest() {
        UUID id = UUID.randomUUID();
        Isochrone expected = new Isochrone();

        IsochroneMapper mapper = mock(IsochroneMapper.class);
        when(mapper.getById(id)).thenReturn(expected);

        IsochroneDAO dao = new IsochroneDAO(mapper, null);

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
        IsochroneDAO dao = new IsochroneDAO(mapper, new IsochroneApiSettingsFactory());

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
        IsochroneDAO dao = new IsochroneDAO(mapper, new IsochroneApiSettingsFactory());
        dao.calculateIsochrone(isochrone);
        Thread.sleep(100);
        Mockito.verify(mapper, times(1)).calculateIsochrones(isochrone.getId(), 7200, 300);
        Mockito.verify(mapper, times(1)).markIsochroneCalculated(isochrone.getId());
        Mockito.verify(mapper, times(1)).generateVoronoiPolygons(isochrone.getId());
        Mockito.verify(mapper, times(1)).getForUpdate(isochrone.getId());
    }
}