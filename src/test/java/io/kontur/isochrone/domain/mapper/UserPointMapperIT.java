package io.kontur.isochrone.domain.mapper;

import io.kontur.isochrone.domain.UserPoint;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.session.SqlSessionManager;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import javax.sql.DataSource;
import java.util.UUID;

import static io.kontur.isochrone.domain.enums.OsrmProfile.FOOT;
import static org.junit.Assert.*;

@RunWith(SpringRunner.class)
@SpringBootTest
public class UserPointMapperIT {

    private UserPointMapper mapper;
    @Autowired
    DataSource dataSource;
    @Autowired
    private SqlSessionFactory sessionFactory;

    public void init() {
        mapper = SqlSessionManager.newInstance(sessionFactory).getMapper(UserPointMapper.class);
    }

    @Test
    public void mapperTest() {
        init();
        createTest();
        UserPoint userPoint = getByGeometryTest();
        markCalculatedTest(userPoint.getId());
    }

    private void createTest() {
        mapper.createOrGetByParams("POINT(0 1)", FOOT, 10, false);
        UserPoint userPoint = mapper.getByParams("POINT(0 1)", FOOT, 10, false);
        assertNotNull(userPoint.getId());
    }

    private UserPoint getByGeometryTest() {
        UserPoint userPoint = mapper.getByParams("POINT(0 1)", FOOT, 10, false);
        assertNotNull(userPoint);
        userPoint = mapper.getByParams("POINT(0 1)", FOOT, 10, false);
        assertEquals("POINT(0 1)", userPoint.getGeom());
        return userPoint;
    }

    private void markCalculatedTest(UUID uuid) {
        mapper.markPointCalculated(uuid);
        UserPoint userPoint = mapper.getByParams("POINT(0 1)", FOOT, 10, false);
        assertNotNull(userPoint);
        assertTrue(userPoint.isCalculated());
    }
}