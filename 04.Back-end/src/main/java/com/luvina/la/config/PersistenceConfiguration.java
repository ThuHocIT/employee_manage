package com.luvina.la.config;

/**
 * Copyright(C) 2026 Luvina Software Company
 * <p>
 * PersistenceConfiguration.java, 4/10/2026 nathu303
 */

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import javax.sql.DataSource;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * Cấu hình persistence (Database connection).
 * Lớp này cấu hình:
 * - Data source (HikariCP)
 * - JPA repositories
 * - Entity scanning
 * - Component scanning
 *
 * @author nathu303
 * @since 1.0
 */
@Configuration
@ComponentScan({"com.luvina.la"})
@EntityScan("com.luvina.la.entity")
@EnableJpaRepositories("com.luvina.la.repository")
@ConfigurationProperties("spring.datasource")
public class PersistenceConfiguration extends HikariConfig {

    /** Spring Environment chứa các thông tin cấu hình */
    private final Environment env;

    /**
     * Constructor khởi tạo PersistenceConfiguration.
     *
     * @param env Spring Environment object
     */
    PersistenceConfiguration(Environment env) {
        this.env = env;
    }

    /**
     * Tạo Data Source (HikariCP Connection Pool).
     * Disable auto-commit để hỗ trợ transaction management tốt hơn.
     *
     * @return DataSource
     */
    @Bean
    DataSource dataSource() {
        this.setAutoCommit(false);
        return new HikariDataSource(this);
    }
}
