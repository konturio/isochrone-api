package io.kontur.isochrone.domain.mapper;

import io.bootique.BQRuntime;
import io.bootique.test.junit.BQTestFactory;
import io.kontur.isochrone.config.ApplicationModule;
import io.kontur.isochrone.config.MyBatisModule;
import io.kontur.isochrone.domain.UserPoint;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;

import java.util.UUID;

import static org.junit.Assert.*;

public class UserPointMapperIT {

    @ClassRule
    public static BQTestFactory testFactory = new BQTestFactory();

    private static BQRuntime runtime;
    private static UserPointMapper mapper;

    @BeforeClass
    public static void setUp() {
        runtime = testFactory.app("--config=src/test/resources/config.yaml", "-u")
                .autoLoadModules()
                .module(ApplicationModule.class)
                .module(MyBatisModule.class)
                .createRuntime();
        runtime.run();
        mapper = runtime.getInstance(UserPointMapper.class);
    }

    @AfterClass
    public static void tearDown() {
        if (runtime != null) {
            runtime.shutdown();
        }
    }

    @Test
    public void mapperTest() {
        createTest();
        UserPoint userPoint = getByGeometryTest();
        markCalculatedTest(userPoint.getId());
    }

    private void createTest() {
        UserPoint userPoint = new UserPoint();
        userPoint.setGeom("POINT(0 1)");
        mapper.create(userPoint);
        assertNotNull(userPoint.getId());
    }

    private UserPoint getByGeometryTest() {
        UserPoint userPoint = mapper.getByGeometry("POINT(0 1)");
        assertNotNull(userPoint);
        assertEquals("POINT(0 1)", userPoint.getGeom());
        return userPoint;
    }

    private void markCalculatedTest(UUID uuid) {
        mapper.markPointCalculated(uuid);
        UserPoint userPoint = mapper.getByGeometry("POINT(0 1)");
        assertNotNull(userPoint);
        assertTrue(userPoint.isCalculated());
    }
}