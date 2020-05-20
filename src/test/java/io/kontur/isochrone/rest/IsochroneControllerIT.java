package io.kontur.isochrone.rest;

import io.kontur.isochrone.test.AbstractFunctionalIT;
import io.kontur.isochrone.processor.CalculationModes;
import org.junit.jupiter.api.Test;

import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import static com.jayway.jsonpath.matchers.JsonPathMatchers.hasJsonPath;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.is;

public class IsochroneControllerIT extends AbstractFunctionalIT {

    @Test
    public void configurationApiShouldReturnExpectedConfigs() {
        //GIVEN
        //WHEN
        Response response = webClient.path("isochrone/configuration").request(MediaType.APPLICATION_JSON_TYPE).get();
        //THEN
        String json = assertStatusAndReadBody(response, Response.Status.OK);
        assertThat(json, hasJsonPath("$.min_value", is(0)));
        assertThat(json, hasJsonPath("$.step_size", is(3)));
        assertThat(json, hasJsonPath("$.max_value", is(2)));
        assertThat(json, hasJsonPath("$.calculation_modes[*]",
                containsInAnyOrder(CalculationModes.getModeNames().toArray())));
    }
 
}