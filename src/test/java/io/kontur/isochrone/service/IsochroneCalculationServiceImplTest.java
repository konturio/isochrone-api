package io.kontur.isochrone.service;

import io.kontur.isochrone.dao.IsochroneDAO;
import io.kontur.isochrone.dao.UserPointDAO;
import io.kontur.isochrone.domain.Isochrone;
import io.kontur.isochrone.domain.IsochroneArea;
import io.kontur.isochrone.domain.enums.OsrmProfile;
import io.kontur.isochrone.dto.IsochroneDTO;
import io.kontur.isochrone.dto.IsochroneVoronoiDTO;
import io.kontur.isochrone.dto.PopulationApiInputDTO;
import io.kontur.isochrone.dto.PopulationApiOutputDTO;
import org.junit.After;
import org.junit.BeforeClass;
import org.junit.Test;
import org.mockito.Mockito;
import reactor.core.publisher.Flux;
import reactor.core.publisher.FluxSink;

import java.util.*;

import static io.kontur.isochrone.domain.enums.OsrmProfile.FOOT;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.*;

public class IsochroneCalculationServiceImplTest {

    private static IsochroneDAO isochroneDAO;
    private static UserPointDAO userPointDAO;
    private static IsochroneCalculationServiceImpl calculationService;
    private static FluxSink<Isochrone> calculationProcessor;
    private static PopulationService populationService = mock(PopulationService.class);

    @BeforeClass
    @SuppressWarnings("unchecked")
    public static void init() {
        isochroneDAO = mock(IsochroneDAO.class);
        userPointDAO = mock(UserPointDAO.class);
        calculationProcessor = mock(FluxSink.class);
        calculationService = new IsochroneCalculationServiceImpl(userPointDAO, isochroneDAO, populationService, calculationProcessor);
    }

    @After
    public void cleanup() {
        Mockito.reset(isochroneDAO);
    }

    @Test
    public void obtainIsochroneByIdTest() {
        UUID uuid = UUID.randomUUID();

        IsochroneDTO dto = new IsochroneDTO();
        dto.setId(uuid);

        Isochrone expectedResult =  new Isochrone(UUID.randomUUID(), false, FOOT);
        expectedResult.setCalculated(true);

        when(isochroneDAO.getById(uuid)).thenReturn(Optional.of(expectedResult));

        Isochrone isochrone = calculationService.obtainIsochrone(dto);

        assertEquals(expectedResult, isochrone);
        Mockito.verify(isochroneDAO, times(1)).getById(any());
        Mockito.verify(isochroneDAO, times(0)).getByParams(any(), any(), anyBoolean(), any());
        Mockito.verify(isochroneDAO, times(0)).createOrGetByParams(any(), any(), anyBoolean(), any());
        Mockito.verify(calculationProcessor, times(0)).next(any());
    }

    @Test
    public void obtainIsochroneByParamsTest() {
        IsochroneDTO dto = new IsochroneDTO();
        dto.setShape("POLYGON((34.49 34.1,36.8 34.1,36.8 33.37,34.49 33.37,34.49 34.1))");
        dto.setPoints("POLYGON((34.54 32.19,35.06 32.19,35.06 31.96,34.54 31.96,34.54 32.19))");
        dto.setReversed(false);
        dto.setOsrmProfile(FOOT);

        Isochrone expectedResult = new Isochrone(UUID.randomUUID(), false, FOOT);

        when(isochroneDAO.getById(any())).thenReturn(Optional.empty());
        when(isochroneDAO.createOrGetByParams(dto.getPoints(), dto.getShape(), false, FOOT))
                .thenReturn(expectedResult);

        Isochrone isochrone = calculationService.obtainIsochrone(dto);

        assertEquals(expectedResult, isochrone);
        Mockito.verify(isochroneDAO, times(0)).getById(any());
        Mockito.verify(isochroneDAO, times(1)).createOrGetByParams(any(), any(), anyBoolean(), any());
        Mockito.verify(calculationProcessor, times(0)).next(any());
    }

    @Test
    public void startCalculationTest() {
        IsochroneDTO dto = new IsochroneDTO();
        dto.setShape("POLYGON((34.49 34.1,36.8 34.1,36.8 33.37,34.49 33.37,34.49 34.1))");
        dto.setPoints("POLYGON((34.54 32.19,35.06 32.19,35.06 31.96,34.54 31.96,34.54 32.19))");
        dto.setReversed(false);
        dto.setOsrmProfile(FOOT);

        Isochrone expectedResult = new Isochrone(UUID.randomUUID(), false, FOOT);
        expectedResult.setPoints(dto.getPoints());
        expectedResult.setShape(dto.getShape());

        when(isochroneDAO.getById(any())).thenReturn(Optional.empty());
        when(isochroneDAO.createOrGetByParams(dto.getPoints(), dto.getShape(), false, FOOT)).thenReturn(expectedResult);

        Isochrone isochrone = calculationService.obtainIsochrone(dto);

        assertEquals(expectedResult, isochrone);
        Mockito.verify(isochroneDAO, times(0)).getById(any());
        Mockito.verify(isochroneDAO, times(1))
                .createOrGetByParams(dto.getPoints(), dto.getShape(), false, FOOT);
        Mockito.verify(calculationProcessor, times(1)).next(any());
    }

    @Test
    public void calculatePopulationTest() {
        PopulationService populationService = new PopulationServiceMock();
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
            isochroneDAO, populationService, null);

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
        PopulationService populationService = new PopulationServiceMock();
        IsochroneDAO isochroneDAO = mock(IsochroneDAO.class);
        UUID uuid = UUID.randomUUID();
        Isochrone isochrone = new Isochrone(uuid, false, FOOT);
        isochrone.setPoints("POINT(37.4357 34.7117)");
        when(isochroneDAO.getVoronoiIsochrone(uuid)).thenReturn(Collections.emptyList());
        when(isochroneDAO.getById(uuid)).thenReturn(Optional.of(isochrone));

        IsochroneArea area1 = new IsochroneArea(1L);
        area1.setMin(5);
        area1.setGeom("POLYGON((36.710 35.287,37.194 35.287,37.194 34.711,36.710 34.711,36.710 35.287))");
        IsochroneArea area2 = new IsochroneArea(2L);
        area2.setMin(10);
        area2.setGeom("POLYGON((16.710 15.287,37.194 35.287,37.194 34.711,36.710 34.711,16.710 15.287))");
        List<IsochroneArea> areas = new ArrayList<>();
        areas.add(area1);
        areas.add(area2);
        when(isochroneDAO.getIsochroneAreas(uuid)).thenReturn(areas);

        UserPointDAO userPointDAO = mock(UserPointDAO.class);

        IsochroneCalculationServiceImpl service = new IsochroneCalculationServiceImpl(userPointDAO,
            isochroneDAO, populationService, null);

        Map<String, Map<String, Integer>> result = service.calculatePopulation(uuid.toString()).join();
        verify(isochroneDAO, times(1)).getVoronoiIsochrone(uuid);
        verify(isochroneDAO, times(1)).getById(uuid);
        verify(isochroneDAO, times(1)).getIsochroneAreas(uuid);
        assertEquals(1, result.size());
    }

    private class PopulationServiceMock implements PopulationService {
        @Override
        public Flux<PopulationApiOutputDTO> getDtos(List<PopulationApiInputDTO> apiInput) {
            return Flux.fromStream(apiInput.stream().map(it -> populationApiResult(it.getId())));
        }

        private PopulationApiOutputDTO populationApiResult(String id) {
            PopulationApiOutputDTO dto = new PopulationApiOutputDTO();
            dto.setId(id);
            PopulationApiOutputDTO.Statistic statistic = new PopulationApiOutputDTO.Statistic();
            statistic.setPopulation(372300);
            statistic.setUrban(208603);
            dto.setStatistic(statistic);

            return dto;
        }
    }
}