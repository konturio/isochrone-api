package io.kontur.isochrone.domain.mapper;

import io.kontur.isochrone.AbstractIntegrationTest;
import io.kontur.isochrone.domain.Isochrone;
import org.apache.ibatis.session.SqlSessionManager;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import static org.junit.Assert.*;

public class IsochroneMapperIT extends AbstractIntegrationTest {

    private static IsochroneMapper mapper;

    @BeforeAll
    public static void init() {
        mapper = runtime.getInstance(SqlSessionManager.class).getMapper(IsochroneMapper.class);
    }

    @Test
    @Disabled("waiting for 1.15 testcontainers version. https://github.com/testcontainers/testcontainers-java/pull/2797")
    public void mapperTest() {
        Isochrone isochrone = createTest();
        getByIdTest(isochrone);
        getByGeometryTest(isochrone);
        markCalculatedTest(isochrone);
    }

    private Isochrone createTest() {
        Isochrone isochrone = new Isochrone();
        isochrone.setShape("POLYGON((34.49 34.1,36.8 34.1,36.8 33.37,34.49 33.37,34.49 34.1))");
        isochrone.setPoints("POLYGON((34.54 32.19,35.06 32.19,35.06 31.96,34.54 31.96,34.54 32.19))");
        mapper.create(isochrone);

        assertNotNull(isochrone.getId());

        return isochrone;
    }

    private void getByIdTest(Isochrone isochrone) {
        Isochrone actual = mapper.getById(isochrone.getId());
        assertEquals(isochrone.getId(), actual.getId());
        assertEquals(isochrone.getPoints(), actual.getPoints());
        assertEquals(isochrone.getShape(), actual.getShape());
    }

    private void getByGeometryTest(Isochrone isochrone) {
        Isochrone actual = mapper.getByGeometries(isochrone.getPoints(), isochrone.getShape());
        assertEquals(isochrone.getId(), actual.getId());
        assertEquals(isochrone.getPoints(), actual.getPoints());
        assertEquals(isochrone.getShape(), actual.getShape());
    }

    private void markCalculatedTest(Isochrone isochrone) {
        mapper.markIsochroneCalculated(isochrone.getId());
        Isochrone actual = mapper.getById(isochrone.getId());
        assertFalse(isochrone.isCalculated());
        assertTrue(actual.isCalculated());
    }
}