package io.kontur.isochrone.config;

import com.google.inject.Binder;
import io.bootique.BQCoreModule;
import io.bootique.ConfigModule;
import io.bootique.jetty.JettyModule;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.Objects;
import org.eclipse.jetty.server.handler.ContextHandler;
import org.eclipse.jetty.servlet.DefaultServlet;
import org.eclipse.jetty.util.resource.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 *
 * @author Oleg Kurbatov &lt;okurbatov@objectstyle.com&gt;
 */
public class SwaggerUIModule extends ConfigModule {

    public static final String RESOURCE_BASE = "bq.jetty.servlets.swagger-ui.params.resourceBase";
    public static final String PATH_INFO_ONLY = "bq.jetty.servlets.swagger-ui.params.pathInfoOnly";
    private static final Logger LOGGER = LoggerFactory.getLogger(SwaggerUIModule.class);
    
    @Override
    public void configure(Binder binder) {
        String resourceBase = "META-INF/resources/webjars/swagger-ui/3.17.4/";
        BQCoreModule.extend(binder)
                .setProperty(RESOURCE_BASE, resourceBase)
                .setProperty(PATH_INFO_ONLY, "true");
        List<URL> resources = new ArrayList<>();
        try {
            Enumeration<URL> res = this.getClass().getClassLoader().getResources(resourceBase);
            while (res.hasMoreElements()) {
                resources.add(res.nextElement());
            }
        } catch (IOException e) {
            LOGGER.warn("Cannot determine resources for Swagger UI.", e);
        }
        JettyModule.extend(binder).addServlet(new DefaultServlet() {
            @Override
            public Resource getResource(String pathInContext) {
                return resources.stream()
                        .map(url -> {
                            try {
                                return ContextHandler.getContextHandler(getServletContext()).newResource(url).addPath(pathInContext);
                            } catch (IOException e) {
                                LOGGER.warn("Cannot create a resource for {} in {}", pathInContext, url, e);
                                return null;
                            }
                        })
                        .filter(Objects::nonNull)
                        .filter(Resource::exists)
                        .findFirst()
                        .orElse(super.getResource(pathInContext));
            }
        }, "swagger-ui", "/swagger-ui/*");
    }
    
}
