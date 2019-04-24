package io.kontur.isochrone.domain.mapper;

import io.kontur.isochrone.AbstractIntegrationTest;
import io.kontur.isochrone.domain.Isochrone;
import org.apache.ibatis.builder.StaticSqlSource;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.ResultMap;
import org.apache.ibatis.mapping.ResultMapping;
import org.apache.ibatis.mapping.SqlCommandType;
import org.apache.ibatis.session.Configuration;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.ArrayList;

import static org.junit.Assert.*;

public class IsochroneMapperIT extends AbstractIntegrationTest {

    private static IsochroneMapper mapper;

    @BeforeClass
    public static void init() {
        mapper = runtime.getInstance(IsochroneMapper.class);
    }

    @Test
    public void mapperTest() {
        Isochrone isochrone = createTest();
        getByIdTest(isochrone);
        getByGeometryTest(isochrone);
        isochroneCalculationTest(isochrone);
        markCalculatedTest(isochrone);
    }

    private Isochrone createTest() {
        Isochrone isochrone = new Isochrone();
        isochrone.setShape("POLYGON((34.49 34.1,36.8 34.1,36.8 33.37,34.49 33.37,34.49 34.1))");
        isochrone.setPoints("POINT(34.7738701200914 32.0797595835806)");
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

    private void isochroneCalculationTest(Isochrone isochrone) {
        mapper.calculateIsochrones(isochrone.getId());

        SqlSessionFactory sf = runtime.getInstance(SqlSessionFactory.class);
        try (SqlSession sqlSession = sf.openSession()) {
            String msId = newSelectMappedStatement(
                    String.format("select count(*) from isochrone_areas where isochrone_id = '%s'::uuid", isochrone.getId().toString()),
                    SqlCommandType.SELECT,
                    sqlSession, Long.class);

            Object o = sqlSession.selectOne(msId);
            assertTrue(((Long) o) > 1);
        }
    }

    private void markCalculatedTest(Isochrone isochrone) {
        mapper.markIsochroneCalculated(isochrone.getId());
        Isochrone actual = mapper.getById(isochrone.getId());
        assertFalse(isochrone.isCalculated());
        assertTrue(actual.isCalculated());
    }

    private String newSelectMappedStatement(String sql, SqlCommandType commandType,
                                            SqlSession sqlSession, final Class<?> resultType) {
        String msId = commandType.toString() + "." + sql.hashCode();
        Configuration configuration = sqlSession.getConfiguration();
        StaticSqlSource sqlSource = new StaticSqlSource(configuration, sql);
        MappedStatement ms = new MappedStatement.Builder(configuration, msId, sqlSource, commandType)
                .resultMaps(new ArrayList<ResultMap>() {
                    {
                        add(new ResultMap.Builder(configuration, "defaultResultMap", resultType,
                                new ArrayList<ResultMapping>(0)).build());
                    }
                })
                .build();
        configuration.addMappedStatement(ms);
        return msId;
    }
}