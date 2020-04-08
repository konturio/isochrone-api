package io.kontur.isochrone;

import io.bootique.BQRuntime;
import io.bootique.test.junit.BQTestFactory;
import org.apache.ibatis.session.SqlSessionFactory;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;

import static org.junit.Assert.assertNotNull;

public class IsochroneCalculationAppIT {
    
    @ClassRule
    public static BQTestFactory testFactory = new BQTestFactory();
    
    private static BQRuntime runtime;
    
    @BeforeClass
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

    @Test
    public void mainTest() {
        assertNotNull("Runtime must not be null", runtime);
    }
    
    @Test
    public void testAreaMapper() {
        SqlSessionFactory sf = runtime.getInstance(SqlSessionFactory.class);
    }

}