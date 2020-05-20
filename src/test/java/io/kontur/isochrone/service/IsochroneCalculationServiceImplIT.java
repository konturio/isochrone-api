package io.kontur.isochrone.service;

import io.kontur.isochrone.config.IsochroneApiSettingsFactory;
import io.kontur.isochrone.dao.IsochroneDAO;
import io.kontur.isochrone.dao.UserPointDAO;
import io.kontur.isochrone.domain.Isochrone;
import io.kontur.isochrone.domain.IsochroneArea;
import io.kontur.isochrone.dto.IsochroneVoronoiDTO;
import io.kontur.isochrone.test.AbstractFunctionalIT;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.*;

public class IsochroneCalculationServiceImplIT extends AbstractFunctionalIT {

    @Test
    public void calculatePopulationTest() {
        IsochroneDAO isochroneDAO = mock(IsochroneDAO.class);
        IsochroneVoronoiDTO voronoiDTO = new IsochroneVoronoiDTO();
        voronoiDTO.setGeom("POLYGON((36.710 35.287,37.194 35.287,37.194 34.711,36.710 34.711,36.710 35.287))");
        voronoiDTO.setMin(5);
        voronoiDTO.setPointCoord("POINT(37.4357 34.7117)");
        UUID uuid = UUID.randomUUID();
        when(isochroneDAO.getVoronoiIsochrone(uuid))
                .thenReturn(Collections.singletonList(voronoiDTO));

        UserPointDAO userPointDAO = mock(UserPointDAO.class);

        IsochroneCalculationServiceImpl service = new IsochroneCalculationServiceImpl(userPointDAO,
                isochroneDAO, runtime.getInstance(IsochroneApiSettingsFactory.class).getPopulationAPI(), null);

        Map<String, Map<String, Integer>> result = service.calculatePopulation(uuid.toString()).join();

        verify(isochroneDAO, times(1)).getVoronoiIsochrone(uuid);
        verify(isochroneDAO, times(0)).getById(uuid);
        verify(isochroneDAO, times(0)).getIsochroneAreas(uuid);
        assertEquals(1, result.size());
        assertEquals(1, result.get(voronoiDTO.getPointCoord()).size());
        assertTrue(result.get(voronoiDTO.getPointCoord()).containsKey(String.valueOf(voronoiDTO.getMin())));
        assertEquals(new Integer(372300),
                result.get(voronoiDTO.getPointCoord()).get(String.valueOf(voronoiDTO.getMin())));
    }

    @Test
    public void calculatePopulationForOnePointTest() {
        IsochroneDAO isochroneDAO = mock(IsochroneDAO.class);
        UUID uuid = UUID.randomUUID();
        Isochrone isochrone = new Isochrone();
        isochrone.setPoints("POINT(37.4357 34.7117)");
        isochrone.setId(uuid);
        when(isochroneDAO.getVoronoiIsochrone(uuid)).thenReturn(Collections.emptyList());
        when(isochroneDAO.getById(uuid)).thenReturn(Optional.of(isochrone));

        IsochroneArea area1 = new IsochroneArea();
        area1.setMin(5);
        area1.setId(1L);
        area1.setGeom("POLYGON((36.710 35.287,37.194 35.287,37.194 34.711,36.710 34.711,36.710 35.287))");
        IsochroneArea area2 = new IsochroneArea();
        area2.setMin(10);
        area2.setId(2L);
        area2.setGeom("POLYGON((16.710 15.287,37.194 35.287,37.194 34.711,36.710 34.711,16.710 15.287))");
        List<IsochroneArea> areas = new ArrayList<>();
        areas.add(area1);
        areas.add(area2);
        when(isochroneDAO.getIsochroneAreas(uuid)).thenReturn(areas);

        UserPointDAO userPointDAO = mock(UserPointDAO.class);

        IsochroneCalculationServiceImpl service = new IsochroneCalculationServiceImpl(userPointDAO,
                isochroneDAO, runtime.getInstance(IsochroneApiSettingsFactory.class).getPopulationAPI(), null);

        Map<String, Map<String, Integer>> result = service.calculatePopulation(uuid.toString()).join();
        verify(isochroneDAO, times(1)).getVoronoiIsochrone(uuid);
        verify(isochroneDAO, times(1)).getById(uuid);
        verify(isochroneDAO, times(1)).getIsochroneAreas(uuid);
        assertEquals(1, result.size());
    }
}