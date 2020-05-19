package io.kontur.isochrone.domain.mapper;

import io.kontur.isochrone.AbstractIntegrationTest;
import io.kontur.isochrone.domain.UserPoint;
import org.apache.ibatis.session.SqlSessionManager;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.Assert.*;

public class UserPointMapperIT extends AbstractIntegrationTest {

    private static UserPointMapper mapper;

    @BeforeAll
    public static void init() {
        mapper = runtime.getInstance(SqlSessionManager.class).getMapper(UserPointMapper.class);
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