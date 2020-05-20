package io.kontur.isochrone.test;

import io.bootique.BQRuntime;
import io.bootique.test.junit5.BQTestClassFactory;
import io.kontur.isochrone.IsochroneCalculationApp;
import io.kontur.isochrone.config.IsochroneApiSettingsFactory;
import io.kontur.isochrone.dao.IsochroneDAO;
import io.kontur.isochrone.dao.UserPointDAO;
import io.kontur.isochrone.service.IsochroneCalculationService;
import org.eclipse.jetty.server.Connector;
import org.eclipse.jetty.server.Server;
import org.glassfish.jersey.client.ClientConfig;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.mockito.Mockito;

import javax.ws.rs.client.ClientBuilder;
import javax.ws.rs.client.WebTarget;
import javax.ws.rs.core.Response;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public class AbstractFunctionalIT {

    @RegisterExtension
    public static BQTestClassFactory TEST_FACTORY = new BQTestClassFactory();

    protected static BQRuntime runtime;
    protected static WebTarget webClient;
    protected static IsochroneCalculationService isochroneCalculationServiceMock;

    @BeforeAll
    public static void startJetty() {
        runtime = TEST_FACTORY.app("--server")
                .override(IsochroneCalculationApp.class).with(TestModule.class)
                .autoLoadModules()
                .createRuntime();
        Server jetty = runtime.getInstance(Server.class);
        runtime.run();

        Connector http = jetty.getConnectors()[0];
        String baseUri = http.getServer().getURI().toString();

        IsochroneApiSettingsFactory config = runtime.getInstance(IsochroneApiSettingsFactory.class);
        config.setPopulationAPI(baseUri.endsWith("/") ? baseUri.substring(0, baseUri.length() - 1) : baseUri);

        ClientConfig clientConfig = new ClientConfig();
        webClient = ClientBuilder.newClient(clientConfig).target(http.getServer().getURI());

        isochroneCalculationServiceMock = ((IsochroneCalculationSpyServiceImpl) runtime
                .getInstance(IsochroneCalculationService.class)).delegate;
    }

    @AfterEach
    public void testCleanup() {
        Mockito.reset(isochroneCalculationServiceMock);
        Mockito.reset(runtime.getInstance(UserPointDAO.class));
        Mockito.reset(runtime.getInstance(IsochroneDAO.class));
    }

    protected String assertStatusAndReadBody(Response response, Response.StatusType expectedStatusType) {
        final String json = response.readEntity(String.class);
        assertThat(response.getStatusInfo(), is(expectedStatusType));
        return json;
    }

}
