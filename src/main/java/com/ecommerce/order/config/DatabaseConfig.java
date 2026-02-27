package com.ecommerce.order.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.context.annotation.PropertySource;

/**
 * Database Configuration Profiles
 * 数据库配置环境
 */
@Configuration
public class DatabaseConfig {

    /**
     * H2 Database Configuration
     * H2数据库配置
     */
    @Configuration
    @Profile("h2")
    @PropertySource("classpath:application.yml")
    public static class H2Config {
        // H2 specific configuration if needed
    }

    /**
     * MySQL Database Configuration
     * MySQL数据库配置
     */
    @Configuration
    @Profile("mysql")
    @PropertySource("classpath:application-mysql.yml")
    public static class MySQLConfig {
        // MySQL specific configuration if needed
    }

    /**
     * PostgreSQL Database Configuration
     * PostgreSQL数据库配置
     */
    @Configuration
    @Profile("postgresql")
    @PropertySource("classpath:application-postgresql.yml")
    public static class PostgreSQLConfig {
        // PostgreSQL specific configuration if needed
    }
}