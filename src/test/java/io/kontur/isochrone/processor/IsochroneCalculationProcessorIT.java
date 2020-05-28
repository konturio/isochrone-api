package io.kontur.isochrone.processor;

import io.bootique.di.Key;
import io.bootique.di.TypeLiteral;
import io.kontur.isochrone.dao.IsochroneDAO;
import io.kontur.isochrone.dao.UserPointDAO;
import io.kontur.isochrone.domain.Isochrone;
import io.kontur.isochrone.domain.UserPoint;
import io.kontur.isochrone.test.AbstractFunctionalIT;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.io.ParseException;
import org.locationtech.jts.io.WKTReader;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import reactor.core.publisher.FluxSink;

import java.util.UUID;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.*;

public class IsochroneCalculationProcessorIT extends AbstractFunctionalIT {

    private final WKTReader wktReader = new WKTReader();


    @Test
    @DisplayName("calculation processor should run walking time spanning tree calculation by default for both points and run isochrone calculation")
    public void testDefaultCalculationMode() throws ParseException {
        //GIVEN
        UserPointDAO userPointDAO = runtime.getInstance(UserPointDAO.class);
        doAnswer(a -> {
            UserPoint userPoint = new UserPoint();
            userPoint.setId(UUID.randomUUID());
            userPoint.setGeom(a.getArgumentAt(0, Point.class).toText());
            return userPoint;
        }).when(userPointDAO).getOrCreateUserPoint(any());

        IsochroneDAO isochroneDAO = runtime.getInstance(IsochroneDAO.class);
        FluxSink<Isochrone> processorSink = runtime.getInstance(Key.get(new TypeLiteral<FluxSink<Isochrone>>() {}));
        Isochrone isochrone = createIsochrone();
        Geometry point1 = wktReader.read("POINT (37.4357 34.7117)");
        Geometry point2 = wktReader.read("POINT (22.673 14.7389)");

        //WHEN
        processorSink.next(isochrone);
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        //THEN
        ArgumentCaptor<Point> passedGeometries = ArgumentCaptor.forClass(Point.class);
        Mockito.verify(userPointDAO, times(2)).getOrCreateUserPoint(passedGeometries.capture());
        assertThat(passedGeometries.getAllValues(), containsInAnyOrder(point1, point2));

        Mockito.verify(userPointDAO, times(2)).generateSpanningTree(any());

        Mockito.verify(isochroneDAO, times(1)).calculateIsochrone(any());
    }

    private Isochrone createIsochrone() {
        Isochrone isochrone = new Isochrone();
        isochrone.setId(UUID.randomUUID());
        isochrone.setCalculated(false);
        isochrone.setPoints("MULTIPOINT(37.4357 34.7117, 22.673 14.7389)");
        return isochrone;
    }
}