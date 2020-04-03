package io.kontur.isochrone;

import io.bootique.BQRuntime;
import io.bootique.test.junit.BQTestFactory;
import io.kontur.isochrone.config.MyBatisModule;
import io.kontur.isochrone.domain.Isochrone;
import io.kontur.isochrone.domain.mapper.IsochroneMapper;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.mybatis.guice.transactional.Transactional;

import javax.inject.Singleton;

import static org.junit.Assert.*;

public class TransactionAnnotationIT {

    @ClassRule
    public static BQTestFactory testFactory = new BQTestFactory();

    protected static BQRuntime runtime;

    @BeforeClass
    public static void setUp() {
        runtime = testFactory.app("--config=src/test/resources/config.yaml", "-u")
                .autoLoadModules()
                .module(binder -> {
                    binder.bind(TransactionalMethodAnnotationTestDao.class).in(Singleton.class);
                    binder.bind(TransactionalClassAnnotationTestDao.class).in(Singleton.class);
                })
                .module(MyBatisModule.class)
                .createRuntime();
        runtime.run();
    }

    @Test
    public void testTransactionalClassAnnotation() {
        IsochroneMapper mapper = runtime.getInstance(IsochroneMapper.class);
        TransactionalClassAnnotationTestDao dao = runtime.getInstance(TransactionalClassAnnotationTestDao.class);
        Isochrone isochrone = dao.createTest(mapper);

        Isochrone actual = mapper.getById(isochrone.getId());
        assertNull("@Transactional annotation doesn't work for classes.", actual);
    }

    @Test
    public void testTransactionalMethodAnnotation() {
        IsochroneMapper mapper = runtime.getInstance(IsochroneMapper.class);
        TransactionalMethodAnnotationTestDao dao = runtime.getInstance(TransactionalMethodAnnotationTestDao.class);
        Isochrone isochrone = dao.createTest(mapper);

        Isochrone actual = mapper.getById(isochrone.getId());
        assertNull("@Transactional annotation doesn't work for methods.", actual);
    }

    @Transactional
    public static class TransactionalClassAnnotationTestDao {
        public Isochrone createTest(IsochroneMapper mapper) {
            Isochrone isochrone = new Isochrone();
            isochrone.setShape("POLYGON((34.49 34.1,36.8 34.1,36.8 33.37,34.49 33.37,34.49 34.1))");
            isochrone.setPoints("POLYGON((34.54 32.19,35.06 32.19,35.06 31.96,34.54 31.96,34.54 32.19))");

            mapper.create(isochrone);

            assertNotNull(isochrone.getId());

            try {
                Isochrone brokenIsochrone = new Isochrone();
                brokenIsochrone.setPoints("POLYGON((34.54 32.19 35.06 32.19,35.06 31.96,34.54 31.96,34.54 32.19))");
                mapper.create(brokenIsochrone);

            } catch (Exception e) {
                //skip it
            }
            return isochrone;
        }
    }

    public static class TransactionalMethodAnnotationTestDao {

        @Transactional
        public Isochrone createTest(IsochroneMapper mapper) {
            Isochrone isochrone = new Isochrone();
            isochrone.setShape("POLYGON((34.49 34.1,36.8 34.1,36.8 33.37,34.49 33.37,34.49 34.1))");
            isochrone.setPoints("POLYGON((34.54 32.19,35.06 32.19,35.06 31.96,34.54 31.96,34.54 32.19))");

            mapper.create(isochrone);

            assertNotNull(isochrone.getId());

            try {
                Isochrone brokenIsochrone = new Isochrone();
                brokenIsochrone.setPoints("POLYGON((34.54 32.19 35.06 32.19,35.06 31.96,34.54 31.96,34.54 32.19))");
                mapper.create(brokenIsochrone);

            } catch (Exception e) {
                //skip it
            }
            return isochrone;
        }
    }


}
