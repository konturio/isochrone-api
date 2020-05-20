package io.kontur.isochrone.rest;

import io.kontur.isochrone.domain.Isochrone;
import io.kontur.isochrone.dto.IsochroneDTO;
import io.kontur.isochrone.processor.CalculationModes;
import io.kontur.isochrone.test.AbstractFunctionalIT;
import org.junit.jupiter.api.Test;
import org.mockito.invocation.InvocationOnMock;

import javax.ws.rs.client.Entity;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.UUID;

import static org.mockito.Matchers.any;
import static org.mockito.Mockito.*;

public class PointsControllerIT extends AbstractFunctionalIT {

    @Test
    public void pointsEndpointShouldReceiveCalculationModeAndDirectionParams() {
        //GIVEN
        doAnswer(this::checkIsochroneCalculationServiceMethodCallParams)
                .when(isochroneCalculationServiceMock).obtainIsochrone(any());

        //WHEN
        Response response = webClient.path("points").request()
                .put(Entity.entity("{\"direction\": \"to\",\"mode\": \"car_distance\"}",
                        MediaType.APPLICATION_JSON_TYPE));

        //THEN
        assertStatusAndReadBody(response, Response.Status.OK);
        verify(isochroneCalculationServiceMock, times(1)).obtainIsochrone(any());
    }

    private Isochrone checkIsochroneCalculationServiceMethodCallParams(InvocationOnMock a) {
        IsochroneDTO dto = (IsochroneDTO) a.getArguments()[0];
        if (CalculationModes.CAR_DISTANCE.name.equals(dto.getMode()) && "to".equals(dto.getDirection())) {
            Isochrone isochrone = new Isochrone();
            isochrone.setId(UUID.randomUUID());
            return isochrone;
        } else {
            throw new RuntimeException("IsochroneCalculationService.obtainIsochrone dto doesn't match to expected");
        }
    }

}
