package io.kontur.isochrone.service;

import io.kontur.isochrone.ApplicationServerIT;
import io.kontur.isochrone.config.IsochroneApiSettingsFactory;
import io.kontur.isochrone.dao.IsochroneDAO;
import io.kontur.isochrone.dao.UserPointDAO;
import io.kontur.isochrone.dto.IsochroneVoronoiDTO;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class IsochroneCalculationServiceImplIt extends ApplicationServerIT {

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
                isochroneDAO, runtime.getInstance(IsochroneApiSettingsFactory.class), null);

        Map<String, Map<String, Integer>> result = service.calculatePopulation(uuid.toString()).join();
        assertEquals(1, result.size());
        assertEquals(1, result.get(voronoiDTO.getPointCoord()).size());
        assertTrue(result.get(voronoiDTO.getPointCoord()).containsKey(String.valueOf(voronoiDTO.getMin())));
        assertEquals(new Integer(372300),
                result.get(voronoiDTO.getPointCoord()).get(String.valueOf(voronoiDTO.getMin())));
    }
}