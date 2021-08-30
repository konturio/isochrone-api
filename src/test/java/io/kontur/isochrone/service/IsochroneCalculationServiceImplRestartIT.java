package io.kontur.isochrone.service;

import io.kontur.isochrone.dao.IsochroneDAO;
import io.kontur.isochrone.dao.UserPointDAO;
import io.kontur.isochrone.domain.Isochrone;
import org.junit.After;
import org.junit.BeforeClass;
import org.junit.Test;
import org.mockito.Mockito;
import reactor.core.publisher.FluxSink;

import java.util.Arrays;
import java.util.Collections;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.mockito.Mockito.*;

public class IsochroneCalculationServiceImplRestartIT {

    private static IsochroneDAO isochroneDAO;
    private static UserPointDAO userPointDAO;
    private static FluxSink<Isochrone> calculationProcessor;
    private static PopulationService populationService;

    @BeforeClass
    @SuppressWarnings("unchecked")
    public static void init() {
        isochroneDAO = mock(IsochroneDAO.class);
        userPointDAO = mock(UserPointDAO.class);
        calculationProcessor = mock(FluxSink.class);
        populationService = mock(PopulationService.class);
    }

    @After
    public void cleanup() {
        Mockito.reset(isochroneDAO);
        Mockito.reset(userPointDAO);
        Mockito.reset(calculationProcessor);
    }

    ExecutorService executorService() {
        return Executors.newSingleThreadExecutor();
    }

    @Test
    public void runSingleIsochroneTest() throws Exception {

        Isochrone isochrone = getIsochrone();

        when(isochroneDAO.getNotCalculated()).thenReturn(Collections.singletonList(isochrone));
        IsochroneCalculationServiceImpl service = new IsochroneCalculationServiceImpl(userPointDAO, isochroneDAO, executorService(),
            populationService, calculationProcessor);
        service.recalculateOnStartup().run(new String[]{});

        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        verify(isochroneDAO, times(1)).getNotCalculated();
        verify(calculationProcessor, times(1)).next(isochrone);
    }

    @Test
    public void runMultipleIsochronesTest() throws Exception {

        Isochrone isochrone1 = getIsochrone();
        Isochrone isochrone2 = getIsochrone();
        Isochrone isochrone3 = getIsochrone();

        when(isochroneDAO.getNotCalculated()).thenReturn(Arrays.asList(isochrone1, isochrone2, isochrone3));

        IsochroneCalculationServiceImpl service = new IsochroneCalculationServiceImpl(userPointDAO, isochroneDAO, executorService(),
            populationService, calculationProcessor);
        service.recalculateOnStartup().run(new String[]{});

        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        verify(isochroneDAO, times(1)).getNotCalculated();
        verify(calculationProcessor, times(3)).next(any(Isochrone.class));
    }

    private Isochrone getIsochrone() {
        Isochrone isochrone = new Isochrone();
        isochrone.setPoints("POINT(0 0)");
        isochrone.setCalculated(false);
        isochrone.setId(UUID.randomUUID());
        return isochrone;
    }
}