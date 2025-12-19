package es.gob.ad.servicios.horizontales.trama.migracion.config;

import javax.sql.DataSource;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

@Configuration
public class ViejoTramaDataSourceConfig {

//    @Bean(name = "viejoTramaDatasource")
//    @ConfigurationProperties(prefix = "spring.viejotrama.datasource")
//    public DataSource sourceDataSource() {
//        return DataSourceBuilder.create().build();
//    }
    
    @Bean(name = "viejoTramaDatasource")
    @ConfigurationProperties(prefix = "viejotrama.datasource")
    public DataSource sourceDataSource(Environment env) {
        String url = env.getProperty("viejotrama.datasource.url");
        String username = env.getProperty("viejotrama.datasource.username");
        String password = env.getProperty("viejotrama.datasource.password");
        String driver = env.getProperty("viejotrama.datasource.driver-class-name");

        return DataSourceBuilder.create()
                .url(url)
                .username(username)
                .password(password)
                .driverClassName(driver)
                .build();
    }
}
