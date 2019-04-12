package io.kontur.isochrone.config;

import com.google.inject.Binder;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.matcher.AbstractMatcher;
import io.bootique.ConfigModule;
import io.bootique.config.ConfigurationFactory;
import io.bootique.jdbc.DataSourceFactory;
import io.bootique.type.TypeRef;
import java.util.Map;
import java.lang.reflect.Method;
import javax.inject.Provider;
import javax.sql.DataSource;
import io.kontur.isochrone.dao.UserPointDAO;
import io.kontur.isochrone.domain.mapper.UserPointMapper;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.session.Configuration;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;
import org.apache.ibatis.session.SqlSessionManager;
import org.apache.ibatis.transaction.TransactionFactory;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.mybatis.guice.transactional.Transactional;
import org.mybatis.guice.transactional.TransactionalMethodInterceptor;
import io.kontur.isochrone.dao.IsochroneDAO;
import io.kontur.isochrone.domain.mapper.IsochroneMapper;
import static com.google.inject.matcher.Matchers.*;

/**
 * Configuration for MyBatis data mapper.
 *
 * @author Oleg Kurbatov &lt;okurbatov@objectstyle.com&gt;
 */
public class MyBatisModule extends ConfigModule {

    protected static final AbstractMatcher<Method> DECLARED_BY_OBJECT = new AbstractMatcher<Method>() {
        @Override
        public boolean matches(Method method) {
            return method.getDeclaringClass() == Object.class;
        }
    };

    protected static final AbstractMatcher<Method> SYNTHETIC = new AbstractMatcher<Method>() {
        @Override
        public boolean matches(Method method) {
            return method.isSynthetic();
        }
    };

    public MyBatisModule() {
        super("myBatis");
    }

    @Override
    public void configure(Binder binder) {
        bindTransactionInterceptors(binder);
        binder.bind(TransactionFactory.class)
                .to(JdbcTransactionFactory.class)
                .in(Singleton.class);
        binder.bind(IsochroneDAO.class).in(Singleton.class);
        binder.bind(UserPointDAO.class).in(Singleton.class);
    }

    @Provides
    @Singleton
    public SqlSessionFactory provideSessionFactory(
            ConfigurationFactory configFactory,
            Provider<DataSourceFactory> dsFactory,
            TransactionFactory transactionFactory
    ) {
        Map<String, String> conf = configFactory.config(new TypeRef<Map<String, String>>() {}, configPrefix);
        DataSource ds = dsFactory.get().forName(conf.get("datasource"));
        Environment env = new Environment("isochrone", transactionFactory, ds);
        Configuration configuration = new Configuration(env);
        configuration.getTypeAliasRegistry().registerAliases("io.kontur.isochrone.domain");
        configuration.getTypeHandlerRegistry().register("io.kontur.isochrone.domain.typehandler");
        configuration.addMappers("io.kontur.isochrone.domain.mapper");
        return new SqlSessionFactoryBuilder().build(configuration);
    }

    @Provides
    @Singleton
    public SqlSessionManager provideSessionManager(Provider<SqlSessionFactory> sessionFactory) {
        return SqlSessionManager.newInstance(sessionFactory.get());
    }
    
    @Provides
    @Singleton
    public IsochroneMapper provideIsochroneMapper(Provider<SqlSessionManager> sessionManager) {
        return sessionManager.get().getMapper(IsochroneMapper.class);
    }

    @Provides
    @Singleton
    public UserPointMapper provideUserPointMapper(Provider<SqlSessionManager> sessionManager) {
        return sessionManager.get().getMapper(UserPointMapper.class);
    }

    private void bindTransactionInterceptors(Binder binder) {
        // transactional interceptor
        TransactionalMethodInterceptor interceptor = new TransactionalMethodInterceptor();
        binder.requestInjection(interceptor);
        binder.bindInterceptor(
                any(),
                not(SYNTHETIC).and(not(DECLARED_BY_OBJECT)).and(annotatedWith(Transactional.class)),
                interceptor
        );
        // Intercept classes annotated with Transactional, but avoid "double"
        // interception when a mathod is also annotated inside an annotated
        // class.
        binder.bindInterceptor(
                annotatedWith(Transactional.class),
                not(SYNTHETIC).and(not(DECLARED_BY_OBJECT)).and(not(annotatedWith(Transactional.class))),
                interceptor
        );
    }

}
