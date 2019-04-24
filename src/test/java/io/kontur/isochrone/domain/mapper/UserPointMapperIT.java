package io.kontur.isochrone.domain.mapper;

import io.kontur.isochrone.AbstractIntegrationTest;
import io.kontur.isochrone.domain.UserPoint;
import org.apache.ibatis.builder.StaticSqlSource;
import org.apache.ibatis.mapping.*;
import org.apache.ibatis.session.Configuration;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.ArrayList;
import java.util.UUID;

import static org.junit.Assert.*;

public class UserPointMapperIT extends AbstractIntegrationTest {

    private static UserPointMapper mapper;

    private final String wktPoint = "POINT(34.773929903 32.079066354)";

    @BeforeClass
    public static void init() {
        mapper = runtime.getInstance(UserPointMapper.class);
    }

    @Test
    public void mapperTest() {
        createTest();
        UserPoint userPoint = getByGeometryTest();
        generateSpanningTree(userPoint.getId());
        markCalculatedTest(userPoint.getId());
    }

    private void createTest() {
        UserPoint userPoint = new UserPoint();
        userPoint.setGeom(wktPoint);
        mapper.create(userPoint);
        assertNotNull(userPoint.getId());
    }

    private UserPoint getByGeometryTest() {
        UserPoint userPoint = mapper.getByGeometry(wktPoint);
        assertNotNull(userPoint);
        assertEquals(wktPoint, userPoint.getGeom());
        return userPoint;
    }

    private void generateSpanningTree(UUID uuid) {
        mapper.generateSpanningTree(uuid);

        SqlSessionFactory sf = runtime.getInstance(SqlSessionFactory.class);
        try (SqlSession sqlSession = sf.openSession()) {
            String msId = newSelectMappedStatement(
                    String.format("select count(*) from spanning_tree where point_id = '%s'::uuid", uuid.toString()),
                    SqlCommandType.SELECT,
                    sqlSession, Long.class);

            Object o = sqlSession.selectOne(msId);
            assertTrue(((Long) o) > 1);
        }
    }

    private void markCalculatedTest(UUID uuid) {
        mapper.markPointCalculated(uuid);
        UserPoint userPoint = mapper.getByGeometry(wktPoint);
        assertNotNull(userPoint);
        assertTrue(userPoint.isCalculated());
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