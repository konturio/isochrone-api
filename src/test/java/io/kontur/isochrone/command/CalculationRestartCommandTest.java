package io.kontur.isochrone.command;

import io.bootique.cli.Cli;
import io.kontur.isochrone.dao.IsochroneDAO;
import io.kontur.isochrone.domain.Isochrone;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import reactor.core.publisher.FluxSink;

import java.util.Arrays;
import java.util.Collections;
import java.util.UUID;

import static org.mockito.Mockito.*;

public class CalculationRestartCommandTest {

    private static IsochroneDAO isochroneDAO;
    private static FluxSink<Isochrone> calculationProcessor;
    private static CalculationRestartCommand calculationRestartCommand = new CalculationRestartCommand(
            () -> calculationProcessor, () -> isochroneDAO);

    @BeforeAll
    @SuppressWarnings("unchecked")
    public static void init() {
        isochroneDAO = mock(IsochroneDAO.class);
        calculationProcessor = mock(FluxSink.class);
    }

    @AfterEach
    public void cleanup() {
        Mockito.reset(isochroneDAO);
        Mockito.reset(calculationProcessor);
    }

    @Test
    public void runSingleIsochroneTest() {

        Isochrone isochrone = getIsochrone();

        when(isochroneDAO.getNotCalculated()).thenReturn(Collections.singletonList(isochrone));

        calculationRestartCommand.run(mock(Cli.class));

        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        verify(isochroneDAO, times(1)).getNotCalculated();
        verify(calculationProcessor, times(1)).next(isochrone);
    }

    @Test
    public void runMultipleIsochronesTest() {

        Isochrone isochrone1 = getIsochrone();
        Isochrone isochrone2 = getIsochrone();
        Isochrone isochrone3 = getIsochrone();

        when(isochroneDAO.getNotCalculated()).thenReturn(Arrays.asList(isochrone1, isochrone2, isochrone3));

        calculationRestartCommand.run(mock(Cli.class));

        try {
            Thread.sleep(100);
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