package io.kontur.isochrone.rest;

import io.swagger.annotations.Contact;
import io.swagger.annotations.Info;
import io.swagger.annotations.SwaggerDefinition;
import javax.ws.rs.Path;

/**
 * Declares generic swagger info.
 *
 * @author Oleg Kurbatov &lt;okurbatov@objectstyle.com&gt;
 */
@Path("/")
@SwaggerDefinition(info = @Info(
        title = "isochrone-api",
        version = "0.1",
        description = "HTTP API for isochrones",
        contact = @Contact(
                name = "Kontur",
                url = "http://kontur.io",
                email = "support@kontur.io"
        )
))
public class RootController {
    
}
