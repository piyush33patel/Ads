package com.ads.analytics.config;

import com.ads.analytics.service.miscellaneous.ProjectSecretService;
import com.zaxxer.hikari.HikariDataSource;
import java.util.Properties;
import javax.sql.DataSource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;

@Slf4j
@Configuration
public class HibernateConfig {

  private final ProjectSecretService secrets;

  public HibernateConfig(ProjectSecretService secrets) {
    this.secrets = secrets;
    log.info("HibernateConfig is now marking");
  }

  @Bean
  public DataSource dataSource() {
    String jdbcUrl = String.format(
        "jdbc:mysql://%s:%d/%s?serverTimezone=UTC&useSSL=true&requireSSL=false",
        secrets.getDatabaseHost(), secrets.getDatabasePort(), secrets.getDatabaseName());
    HikariDataSource ds = new HikariDataSource();
    ds.setJdbcUrl(jdbcUrl);
    ds.setUsername(secrets.getDatabaseUsername());
    ds.setPassword(secrets.getDatabasePassword());
    ds.setDriverClassName("com.mysql.cj.jdbc.Driver");

    //  RDS connection pool per task
    ds.setPoolName("rds-pool");
    ds.setMaximumPoolSize(5);
    ds.setMinimumIdle(1);
    ds.setConnectionTimeout(10_000);
    ds.setIdleTimeout(300_000);
    ds.setMaxLifetime(1_500_000);
    return ds;
  }

  @Bean
  public LocalContainerEntityManagerFactoryBean entityManagerFactory(DataSource dataSource) {
    LocalContainerEntityManagerFactoryBean em = new LocalContainerEntityManagerFactoryBean();
    em.setDataSource(dataSource);
    em.setPackagesToScan("com.ads.analytics.entity");
    em.setJpaVendorAdapter(new HibernateJpaVendorAdapter());

    Properties props = new Properties();
    props.setProperty("hibernate.hbm2ddl.auto", "update");
    em.setJpaProperties(props);
    return em;
  }

  @Bean
  public JpaTransactionManager transactionManager(LocalContainerEntityManagerFactoryBean emf) {
    return new JpaTransactionManager(emf.getObject());
  }
}