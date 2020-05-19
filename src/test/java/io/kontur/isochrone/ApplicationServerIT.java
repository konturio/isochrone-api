package io.kontur.isochrone;

import io.bootique.BQRuntime;
import io.bootique.jersey.JerseyModule;
import io.bootique.test.junit5.BQTestClassFactory;
import io.kontur.isochrone.config.IsochroneApiSettingsFactory;
import io.kontur.isochrone.dto.PopulationApiInputDTO;
import org.eclipse.jetty.server.Connector;
import org.eclipse.jetty.server.Server;
import org.glassfish.jersey.client.ClientConfig;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.locationtech.jts.io.ParseException;
import org.locationtech.jts.io.WKTReader;

import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.client.ClientBuilder;
import javax.ws.rs.client.WebTarget;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public class ApplicationServerIT {

    @RegisterExtension
    public static BQTestClassFactory TEST_FACTORY = new BQTestClassFactory();

    protected static BQRuntime runtime;
    protected WebTarget webClient;
    private static Server jetty;

    @BeforeAll
    public static void startJetty() {

        runtime = TEST_FACTORY.app("--server")
                .module(binder -> {
                    JerseyModule.extend(binder)
                            .addResource(TestPopulationApiResource.class);
                })
                .autoLoadModules()
                .createRuntime();
        jetty = runtime.getInstance(Server.class);
        runtime.run();

        Connector http = jetty.getConnectors()[0];
        String baseUri = http.getServer().getURI().toString();

        IsochroneApiSettingsFactory config = runtime.getInstance(IsochroneApiSettingsFactory.class);
        config.setPopulationAPI(baseUri.endsWith("/") ? baseUri.substring(0, baseUri.length() - 1) : baseUri);
    }

    @BeforeEach
    public void before() {
        Connector http = jetty.getConnectors()[0];
        ClientConfig config = new ClientConfig();
        this.webClient = ClientBuilder.newClient(config).target(http.getServer().getURI());
    }

    protected String assertStatusAndReadBody(Response response, Response.StatusType expectedStatusType) {
        final String json = response.readEntity(String.class);
        assertThat(response.getStatusInfo(), is(expectedStatusType));
        return json;
    }

    @Path("/population")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public static class TestPopulationApiResource {

        @POST
        @Path("/several")
        public String post(List<PopulationApiInputDTO> data) throws ParseException {
            new WKTReader().read(String.valueOf(data.get(0).getGeometry())); //validate incoming parameters
            return "[{\"id\":\"" + data.get(0).getId() + "\",\"statistic\":{\"population\":372300,\"urban\":208603}}]";
        }
    }



}
