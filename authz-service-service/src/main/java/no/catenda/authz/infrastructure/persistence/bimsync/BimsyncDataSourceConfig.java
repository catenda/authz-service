package no.catenda.authz.infrastructure.persistence.bimsync;

import com.zaxxer.hikari.HikariDataSource;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.jdbc.autoconfigure.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
class BimsyncDataSourceConfig {

    @Bean("bimsyncDataSourceProperties")
    @ConfigurationProperties("bimsync.datasource")
    DataSourceProperties bimsyncDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean("bimsyncDataSource")
    @ConfigurationProperties("bimsync.datasource.hikari")
    DataSource bimsyncDataSource(
        @Qualifier("bimsyncDataSourceProperties") DataSourceProperties props) {
        return props.initializeDataSourceBuilder().type(HikariDataSource.class).build();
    }

    @Bean("bimsyncJdbcTemplate")
    JdbcTemplate bimsyncJdbcTemplate(@Qualifier("bimsyncDataSource") DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }
}
