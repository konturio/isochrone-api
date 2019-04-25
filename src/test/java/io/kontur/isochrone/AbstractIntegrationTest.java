package io.kontur.isochrone;

import io.bootique.BQRuntime;
import io.bootique.test.junit.BQTestFactory;
import io.kontur.isochrone.config.ApplicationModule;
import io.kontur.isochrone.config.MyBatisModule;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.ClassRule;

public abstract class AbstractIntegrationTest {

    @ClassRule
    public static BQTestFactory testFactory = new BQTestFactory();

    protected static BQRuntime runtime;

    @BeforeClass
    public static void setUp() {
        runtime = testFactory.app("--config=src/test/resources/config.yaml", "-u")
                .autoLoadModules()
                .module(ApplicationModule.class)
                .module(MyBatisModule.class)
                .createRuntime();
        runtime.run();
    }

    @AfterClass
    public static void tearDown() {
        if (runtime != null) {
            runtime.shutdown();
        }
    }

}
