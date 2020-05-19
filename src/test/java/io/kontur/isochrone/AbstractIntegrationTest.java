package io.kontur.isochrone;

import io.bootique.BQRuntime;
import io.bootique.test.junit5.BQTestClassFactory;
import org.junit.AfterClass;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.extension.RegisterExtension;

public abstract class AbstractIntegrationTest {

    @RegisterExtension
    public static BQTestClassFactory testFactory = new BQTestClassFactory();

    protected static BQRuntime runtime;

    @BeforeAll
    public static void setUp() {
        runtime = testFactory.app("--config=src/test/resources/config.yaml", "-u")
                .autoLoadModules()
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
