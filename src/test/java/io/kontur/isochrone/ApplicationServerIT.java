package io.kontur.isochrone;

import io.bootique.BQRuntime;
import io.bootique.jersey.JerseyModule;
import io.bootique.test.junit.BQTestFactory;
import io.kontur.isochrone.config.ApplicationModule;
import io.kontur.isochrone.config.IsochroneApiSettingsFactory;
import io.kontur.isochrone.config.IsochroneCalculationModule;
import io.kontur.isochrone.config.MyBatisModule;
import io.kontur.isochrone.dto.PopulationApiInputDTO;
import org.eclipse.jetty.server.Connector;
import org.eclipse.jetty.server.Server;
import org.glassfish.jersey.client.ClientConfig;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.locationtech.jts.io.ParseException;
import org.locationtech.jts.io.WKTReader;

import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.ClientBuilder;
import javax.ws.rs.core.MediaType;
import java.net.URI;
import java.util.List;

public class ApplicationServerIT {

    @ClassRule
    public static BQTestFactory TEST_FACTORY = new BQTestFactory().autoLoadModules();

    protected static BQRuntime runtime;
    protected Client client;
    private static Server jetty;
    protected URI baseUri;

    @BeforeClass
    public static void startJetty() {

        runtime = TEST_FACTORY.app()
                .module(binder -> {
                    JerseyModule.extend(binder)
                            .addResource(TestPopulationApiResource.class);
                })
                .autoLoadModules()
                .module(ApplicationModule.class)
                .module(IsochroneCalculationModule.class)
                .module(MyBatisModule.class)
                .createRuntime();
        jetty = runtime.getInstance(Server.class);
        runtime.run();

        Connector http = jetty.getConnectors()[0];
        String baseUri = http.getServer().getURI().toString();


        IsochroneApiSettingsFactory config = runtime.getInstance(IsochroneApiSettingsFactory.class);
        config.setPopulationAPI(baseUri.endsWith("/") ? baseUri.substring(0, baseUri.length() - 1) : baseUri);
    }

    @AfterClass
    public static void stopJetty() throws Exception {
        if (jetty != null) {
            jetty.stop();
        }
        if (runtime != null) {
            runtime.shutdown();
        }
    }

    @Before
    public void before() {
        Connector http = jetty.getConnectors()[0];
        baseUri = http.getServer().getURI();
        ClientConfig config = new ClientConfig();
        this.client = ClientBuilder.newClient(config);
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
