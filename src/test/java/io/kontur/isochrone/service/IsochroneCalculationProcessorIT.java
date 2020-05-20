package io.kontur.isochrone.service;

import io.bootique.di.Key;
import io.bootique.di.TypeLiteral;
import io.kontur.isochrone.dao.IsochroneDAO;
import io.kontur.isochrone.dao.UserPointDAO;
import io.kontur.isochrone.domain.Isochrone;
import io.kontur.isochrone.test.AbstractFunctionalIT;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import reactor.core.publisher.FluxSink;

import java.util.UUID;

import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.times;

public class IsochroneCalculationProcessorIT extends AbstractFunctionalIT {

    @Test
    @DisplayName("calculation processor should run walking time spanning tree calculation by default for both points and run isochrone calculation")
    public void testProcessor() {
        //GIVEN
        UserPointDAO userPointDAO = runtime.getInstance(UserPointDAO.class);
        IsochroneDAO isochroneDAO = runtime.getInstance(IsochroneDAO.class);
        FluxSink<Isochrone> processorSink = runtime.getInstance(Key.get(new TypeLiteral<FluxSink<Isochrone>>() {}));
        Isochrone isochrone = new Isochrone();
        isochrone.setId(UUID.randomUUID());
        isochrone.setCalculated(false);
        isochrone.setPoints("MULTIPOINT(37.4357 34.7117, 22.673 14.7389)");

        //WHEN
        processorSink.next(isochrone);
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        //THEN
        Mockito.verify(userPointDAO, times(2)).generateSpanningTree(anyString());
        Mockito.verify(isochroneDAO, times(1)).calculateIsochrone(any());
    }
}