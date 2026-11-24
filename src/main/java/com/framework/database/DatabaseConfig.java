package com.framework.database;

import javax.sql.DataSource;

import org.springframework.jdbc.datasource.DriverManagerDataSource;

import jakarta.servlet.ServletContext;

public class DatabaseConfig {

    public static DataSource createDataSource(ServletContext context) {

        // Récupérer les paramètres du web.xml
        String driver = context.getInitParameter("db.driver");
        String url = context.getInitParameter("db.url");
        String username = context.getInitParameter("db.username");
        String password = context.getInitParameter("db.password");

        // Vérifier que les paramètres sont présents
        if (driver == null || url == null ||
            username == null || password == null) {

            throw new IllegalStateException(
                "Configuration de la base de données incomplète."
            );
        }

        // Créer le DataSource
        DriverManagerDataSource dataSource =
                new DriverManagerDataSource();

        dataSource.setDriverClassName(driver);
        dataSource.setUrl(url);
        dataSource.setUsername(username);
        dataSource.setPassword(password);

        return dataSource;
    }
}