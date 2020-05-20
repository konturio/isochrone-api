package io.kontur.isochrone.test;

import io.kontur.isochrone.dto.PopulationApiInputDTO;
import org.locationtech.jts.io.ParseException;
import org.locationtech.jts.io.WKTReader;

import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/population")
public class PopulationApiTestResource {

    @POST
    @Path("/several")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public String post(List<PopulationApiInputDTO> data) throws ParseException {
        new WKTReader().read(String.valueOf(data.get(0).getGeometry())); //validate incoming parameters
        return "[{\"id\":\"" + data.get(0).getId() + "\",\"statistic\":{\"population\":372300,\"urban\":208603}}]";
    }
}
