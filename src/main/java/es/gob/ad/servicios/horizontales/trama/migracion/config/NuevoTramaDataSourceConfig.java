package es.gob.ad.servicios.horizontales.trama.migracion.config;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;

import jakarta.persistence.EntityManagerFactory;

@Configuration
@EnableJpaRepositories(
    basePackages = {
        "es.gob.ad.servicios.horizontales.trama.common.persistance",
        "es.gob.ad.servicios.horizontales.trama.migracion.persistence"
    },
    entityManagerFactoryRef = "nuevoTramaEntityManagerFactory",
    transactionManagerRef = "nuevoTramaTransactionManager"
)
public class NuevoTramaDataSourceConfig {

    @Primary
    @Bean(name = "nuevoTramaDataSourceProperties")
    @ConfigurationProperties(prefix = "spring.datasource")
    public DataSourceProperties nuevoTramaDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Primary
    @Bean(name = "nuevoTramaDataSource")
    @ConfigurationProperties(prefix = "spring.datasource.hikari")
    public DataSource nuevoTramaDataSource(
            @Qualifier("nuevoTramaDataSourceProperties") DataSourceProperties properties) {
        return properties.initializeDataSourceBuilder().build();
    }

    @Primary
    @Bean(name = "nuevoTramaEntityManagerFactory")
    public LocalContainerEntityManagerFactoryBean nuevoTramaEntityManagerFactory(
            EntityManagerFactoryBuilder builder,
            @Qualifier("nuevoTramaDataSource") DataSource dataSource) {

        return builder
                .dataSource(dataSource)
                .packages(
                    // 📁 Entidades de common (ya existentes)
                    "es.gob.ad.servicios.horizontales.trama.common.entity",
                    // 📁 Entidades nuevas del servicio de migración
                    "es.gob.ad.servicios.horizontales.trama.migracion.entity"
                )
                .persistenceUnit("nuevoTramaPU")
                .build();
    }

    @Primary
    @Bean(name = "nuevoTramaTransactionManager")
    public PlatformTransactionManager nuevoTramaTransactionManager(
            @Qualifier("nuevoTramaEntityManagerFactory") EntityManagerFactory entityManagerFactory) {
        return new JpaTransactionManager(entityManagerFactory);
    }
}
