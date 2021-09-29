package io.kontur.isochrone.service;

import io.kontur.isochrone.dao.IsochroneDAO;
import io.kontur.isochrone.dao.UserPointDAO;
import io.kontur.isochrone.domain.Isochrone;
import io.kontur.isochrone.processor.IsochroneCalculationProcessor;
import org.junit.BeforeClass;
import org.junit.Test;
import org.mockito.Mockito;
import reactor.core.publisher.FluxSink;

import java.util.UUID;

import static io.kontur.isochrone.domain.enums.OsrmProfile.FOOT;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;

public class IsochroneCalculationProcessorTest {

    private static IsochroneDAO isochroneDAO;
    private static UserPointDAO userPointDAO;

    @BeforeClass
    @SuppressWarnings("unchecked")
    public static void init() {
        isochroneDAO = mock(IsochroneDAO.class);
        userPointDAO = mock(UserPointDAO.class);
    }

    @Test
    public void testProcessor() {

        IsochroneCalculationProcessor calculationProcessor = new IsochroneCalculationProcessor(
            userPointDAO, isochroneDAO, 1);
        FluxSink<Isochrone> processorSink = calculationProcessor.get();
        Isochrone isochrone = new Isochrone(UUID.randomUUID(), false, FOOT, 20);
        isochrone.setCalculated(false);
        isochrone.setPoints("MULTIPOINT(37.4357 34.7117, 22.673 14.7389)");

        processorSink.next(isochrone);

        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        Mockito.verify(userPointDAO, times(2)).generateSpanningTree(anyString(), any(), anyInt(), anyBoolean());
        Mockito.verify(isochroneDAO, times(1)).calculateIsochrone(any());
    }
}