package com.yaatraa.config;

import javax.sql.DataSource;
import org.jooq.DSLContext;
import org.jooq.SQLDialect;
import org.jooq.impl.DataSourceConnectionProvider;
import org.jooq.impl.DefaultConfiguration;
import org.jooq.impl.DefaultDSLContext;
import org.jooq.impl.DefaultExecuteListenerProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.TransactionAwareDataSourceProxy;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@Configuration
@EnableTransactionManagement
public class JooqConfig {

  @Bean
  public DataSourceConnectionProvider connectionProvider(DataSource dataSource) {
    return new DataSourceConnectionProvider(new TransactionAwareDataSourceProxy(dataSource));
  }

  @Bean
  public DefaultConfiguration jooqConfiguration(
      DataSourceConnectionProvider connectionProvider, ExceptionTranslator exceptionTranslator) {
    DefaultConfiguration configuration = new DefaultConfiguration();
    configuration.set(connectionProvider);
    configuration.set(new DefaultExecuteListenerProvider(exceptionTranslator));
    configuration.set(SQLDialect.POSTGRES);
    return configuration;
  }

  @Bean
  public DSLContext dsl(DefaultConfiguration jooqConfiguration) {
    return new DefaultDSLContext(jooqConfiguration);
  }
}
