package io.kontur.isochrone;

import io.bootique.Bootique;
import io.kontur.isochrone.config.ApplicationModule;
import io.kontur.isochrone.config.MyBatisModule;
import io.kontur.isochrone.config.SwaggerUIModule;
import io.kontur.isochrone.config.WebServerModule;

/**
 * This class prepares and launches the application.
 *
 * @author Oleg Kurbatov &lt;okurbatov@objectstyle.com&gt;
 */
public class Launcher {

    public static void main(String[] args) {
        Bootique.app(args)
                .autoLoadModules()
                .module(ApplicationModule.class)
                .module(WebServerModule.class)
                .module(SwaggerUIModule.class)
                .module(MyBatisModule.class)
                .exec()
                .exit();
    }

}
