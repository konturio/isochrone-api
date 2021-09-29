package io.kontur.isochrone.domain.mapper;

import io.kontur.isochrone.domain.Isochrone;
import io.kontur.isochrone.utils.Encoding;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.session.SqlSessionManager;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import javax.sql.DataSource;

import static io.kontur.isochrone.domain.enums.OsrmProfile.FOOT;
import static org.junit.Assert.*;

@RunWith(SpringRunner.class)
@SpringBootTest
public class IsochroneMapperIT {

    private IsochroneMapper mapper;
    @Autowired
    DataSource dataSource;
    @Autowired
    private SqlSessionFactory sessionFactory;

    public void init() {
        mapper = SqlSessionManager.newInstance(sessionFactory).getMapper(IsochroneMapper.class);
    }

    @Test
    public void mapperTest() {
        init();
        Isochrone isochrone = createTest();
        getByIdTest(isochrone);
        getByGeometryTest(isochrone);
        markCalculatedTest(isochrone);
    }

    private Isochrone createTest() {
        String points = Encoding.encodeSql("POLYGON((34.49 34.1,36.8 34.1,36.8 33.37,34.49 33.37,34.49 34.1))");
        String shape = Encoding.encodeSql("POLYGON((34.54 32.19,35.06 32.19,35.06 31.96,34.54 31.96,34.54 32.19))");

        mapper.createIfNotExists(points, shape, false, FOOT, 20);
        Isochrone isochrone = mapper.getByParams(points, shape, false, FOOT, 20);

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
        Isochrone actual = mapper.getByParams(isochrone.getPoints(), isochrone.getShape(), false, FOOT, 20);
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