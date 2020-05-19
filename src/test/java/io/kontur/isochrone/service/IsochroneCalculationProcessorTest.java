package io.kontur.isochrone.service;

import io.kontur.isochrone.config.IsochroneApiSettingsFactory;
import io.kontur.isochrone.dao.IsochroneDAO;
import io.kontur.isochrone.dao.UserPointDAO;
import io.kontur.isochrone.domain.Isochrone;
import io.kontur.isochrone.processor.IsochroneCalculationProcessor;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import reactor.core.publisher.FluxSink;

import java.util.UUID;

import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;

public class IsochroneCalculationProcessorTest {

    @Test
    public void testProcessor()  {
        UserPointDAO userPointDAO = mock(UserPointDAO.class);
        IsochroneDAO isochroneDAO = mock(IsochroneDAO.class);

        IsochroneCalculationProcessor calculationProcessor = new IsochroneCalculationProcessor(
                userPointDAO, isochroneDAO, new IsochroneApiSettingsFactory());
        FluxSink<Isochrone> processorSink = calculationProcessor.get();
        Isochrone isochrone = new Isochrone();
        isochrone.setId(UUID.randomUUID());
        isochrone.setCalculated(false);
        isochrone.setPoints("MULTIPOINT(37.4357 34.7117, 22.673 14.7389)");

        processorSink.next(isochrone);

        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        Mockito.verify(userPointDAO, times(2)).generateSpanningTree(anyString());
        Mockito.verify(isochroneDAO, times(1)).calculateIsochrone(any());
    }
}