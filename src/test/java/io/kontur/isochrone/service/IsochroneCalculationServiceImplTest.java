package io.kontur.isochrone.service;

import io.kontur.isochrone.config.IsochroneApiSettingsFactory;
import io.kontur.isochrone.dao.IsochroneDAO;
import io.kontur.isochrone.dao.UserPointDAO;
import io.kontur.isochrone.domain.Isochrone;
import io.kontur.isochrone.dto.IsochroneDTO;
import org.junit.After;
import org.junit.BeforeClass;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Optional;
import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.*;

public class IsochroneCalculationServiceImplTest {

    private static IsochroneDAO isochroneDAO;
    private static UserPointDAO userPointDAO;
    private static IsochroneCalculationServiceImpl calculationService;

    @BeforeClass
    public static void init() {
        isochroneDAO = mock(IsochroneDAO.class);
        userPointDAO = mock(UserPointDAO.class);
        calculationService = new IsochroneCalculationServiceImpl(
                userPointDAO, isochroneDAO, new IsochroneApiSettingsFactory(),
                new IsochroneCalculationProcessor(userPointDAO, isochroneDAO).get());
    }

    @After
    public void cleanup() {
        Mockito.reset(isochroneDAO);
        Mockito.reset(userPointDAO);
    }

    @Test
    public void obtainIsochroneByIdTest() {
        UUID uuid = UUID.randomUUID();

        IsochroneDTO dto = new IsochroneDTO();
        dto.setId(uuid);

        Isochrone expectedResult = new Isochrone();
        expectedResult.setCalculated(true);

        when(isochroneDAO.getById(uuid)).thenReturn(Optional.of(expectedResult));

        Isochrone isochrone = calculationService.obtainIsochrone(dto);

        assertEquals(expectedResult, isochrone);
        Mockito.verify(isochroneDAO, times(1)).getById(any());
        Mockito.verify(isochroneDAO, times(0)).getByGeometries(any(), any());
        Mockito.verify(isochroneDAO, times(0)).create(any());
    }

    @Test
    public void obtainIsochroneByGeometryTest() {
        IsochroneDTO dto = new IsochroneDTO();
        dto.setShape("POLYGON((34.49 34.1,36.8 34.1,36.8 33.37,34.49 33.37,34.49 34.1))");
        dto.setPoints("POLYGON((34.54 32.19,35.06 32.19,35.06 31.96,34.54 31.96,34.54 32.19))");

        Isochrone expectedResult = new Isochrone();

        when(isochroneDAO.getById(any())).thenReturn(Optional.empty());
        when(isochroneDAO.getByGeometries(dto.getPoints(), dto.getShape())).thenReturn(Optional.of(expectedResult));

        Isochrone isochrone = calculationService.obtainIsochrone(dto);

        assertEquals(expectedResult, isochrone);
        Mockito.verify(isochroneDAO, times(0)).getById(any());
        Mockito.verify(isochroneDAO, times(1)).getByGeometries(any(), any());
        Mockito.verify(isochroneDAO, times(0)).create(any());
    }

    @Test
    public void startCalculationTest() throws InterruptedException {
        IsochroneDTO dto = new IsochroneDTO();
        dto.setShape("POLYGON((34.49 34.1,36.8 34.1,36.8 33.37,34.49 33.37,34.49 34.1))");
        dto.setPoints("POLYGON((34.54 32.19,35.06 32.19,35.06 31.96,34.54 31.96,34.54 32.19))");

        Isochrone expectedResult = new Isochrone();
        expectedResult.setPoints(dto.getPoints());
        expectedResult.setShape(dto.getShape());

        when(isochroneDAO.getById(any())).thenReturn(Optional.empty());
        when(isochroneDAO.getByGeometries(any(), any())).thenReturn(Optional.empty());
        when(isochroneDAO.create(dto)).thenReturn(expectedResult);

        Isochrone isochrone = calculationService.obtainIsochrone(dto);

        Thread.sleep(100);

        assertEquals(expectedResult, isochrone);
        Mockito.verify(isochroneDAO, times(0)).getById(any());
        Mockito.verify(isochroneDAO, times(1)).getByGeometries(dto.getPoints(), dto.getShape());
        Mockito.verify(isochroneDAO, times(1)).create(dto);
        Mockito.verify(isochroneDAO, times(1)).calculateIsochrone(expectedResult);
        Mockito.verify(userPointDAO, times(1)).generateSpanningTree(any());
    }
}