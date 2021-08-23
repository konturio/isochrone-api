package io.kontur.isochrone.config;

import com.zaxxer.hikari.HikariDataSource;
import io.kontur.isochrone.config.settings.IsochroneApiSettingsFactory;
import io.kontur.isochrone.dao.IsochroneDAO;
import io.kontur.isochrone.dao.UserPointDAO;
import io.kontur.isochrone.domain.mapper.IsochroneMapper;
import io.kontur.isochrone.domain.mapper.UserPointMapper;
import io.kontur.isochrone.domain.typehandler.UUIDArrayTypeHandler;
import io.kontur.isochrone.domain.typehandler.UUIDTypeHandler;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;
import org.apache.ibatis.session.SqlSessionManager;
import org.apache.ibatis.transaction.TransactionFactory;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.inject.Singleton;
import javax.sql.DataSource;

@Configuration
public class DataSourceConfig {

    @Autowired
    HikariDataSource hikariDataSource;

    @Bean
    @Singleton
    SqlSessionManager sqlSessionFactory(DataSource dataSource) {
        TransactionFactory transactionFactory =
            new JdbcTransactionFactory();
        Environment environment =
            new Environment("development", transactionFactory, dataSource);
        org.apache.ibatis.session.Configuration configuration = new org.apache.ibatis.session.Configuration(environment);

        configuration.addMapper(IsochroneMapper.class);
        configuration.addMapper(UserPointMapper.class);
        configuration.getTypeHandlerRegistry().register(UUIDArrayTypeHandler.class);
        configuration.getTypeHandlerRegistry().register(UUIDTypeHandler.class);

        SqlSessionFactory sqlSessionFactory =
            new SqlSessionFactoryBuilder().build(configuration);
        return SqlSessionManager.newInstance(sqlSessionFactory);
    }

    @Bean
    @Singleton
    IsochroneDAO provideIsochroneDAO(SqlSessionManager sessionManager,
                                     IsochroneApiSettingsFactory isochroneApiSettingsFactory) {
        return new IsochroneDAO(sessionManager, isochroneApiSettingsFactory.getIsochroneTimeLimitSeconds(),
            isochroneApiSettingsFactory.getIsochroneIntervalSeconds());
    }

    @Bean
    @Singleton
    UserPointDAO provideUserPointDAO(SqlSessionManager sessionManager,
                                     IsochroneApiSettingsFactory settingsFactory) {
        return new UserPointDAO(sessionManager, settingsFactory.getIsochroneTimeLimitSeconds());
    }
}
