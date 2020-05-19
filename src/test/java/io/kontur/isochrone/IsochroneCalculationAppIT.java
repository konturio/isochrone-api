package io.kontur.isochrone;

import io.bootique.BQRuntime;
import io.bootique.test.junit5.BQTestClassFactory;
import org.apache.ibatis.session.SqlSessionFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import static org.junit.Assert.assertNotNull;

public class IsochroneCalculationAppIT {
    
    @RegisterExtension
    public static BQTestClassFactory testFactory = new BQTestClassFactory();
    
    private static BQRuntime runtime;
    
    @BeforeAll
    public static void setUp() {
        runtime = testFactory.app("--config=src/test/resources/config.yaml", "-u")
                .autoLoadModules()
                .createRuntime();
        runtime.run();
    }

    @AfterAll
    public static void tearDown() {
        if (runtime != null) {
            runtime.shutdown();
        }
    }

    @Test
    public void mainTest() {
        assertNotNull("Runtime must not be null", runtime);
    }
    
    @Test
    public void testAreaMapper() {
        SqlSessionFactory sf = runtime.getInstance(SqlSessionFactory.class);
    }

}