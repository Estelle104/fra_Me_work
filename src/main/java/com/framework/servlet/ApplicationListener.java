package com.framework.listener;

import java.util.HashMap;
import java.util.Map;

import javax.sql.DataSource;

import com.framework.database.DatabaseConfig;
import com.framework.database.JpaConfig;
import com.framework.util.Mapping;
import com.framework.util.UtilMethode;
import com.framework.util.Utilitaire;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.core.env.MapPropertySource;

public class ApplicationListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {

        try {

            ServletContext context = sce.getServletContext();

            String pathQr = context.getInitParameter("pathQr");

            // 1. Créer le contexte Spring
            AnnotationConfigApplicationContext spring = new AnnotationConfigApplicationContext();

            Map<String, Object> rabbitProperties = new HashMap<>();

            rabbitProperties.put(
                    "rabbitmq.host",
                    context.getInitParameter("rabbitmq.host"));

            rabbitProperties.put(
                    "rabbitmq.port",
                    context.getInitParameter("rabbitmq.port"));

            rabbitProperties.put(
                    "rabbitmq.username",
                    context.getInitParameter("rabbitmq.username"));

            rabbitProperties.put(
                    "rabbitmq.password",
                    context.getInitParameter("rabbitmq.password"));

            spring.getEnvironment().getPropertySources().addFirst(
                    new MapPropertySource("rabbitMQProperties", rabbitProperties));
                    
            // 2. Récupérer le package des contrôleurs
            String pack = context.getInitParameter("controller");

            // 3. Scanner les contrôleurs
            // spring.scan(pack);
            spring.scan(pack, "service", "messaging");

            // 4. Vérifier la configuration de la base de données
            String dbUrl = context.getInitParameter("db.url");

            if (dbUrl != null && !dbUrl.trim().isEmpty()) {

                // Récupérer les packages JPA
                String entityPackage = context.getInitParameter("entity.package");

                String repositoryPackage = context.getInitParameter("repository.package");

                if (entityPackage == null || repositoryPackage == null) {
                    throw new IllegalStateException(
                            "Les packages entity.package et repository.package sont obligatoires.");
                }

                // 5. Créer le DataSource
                DataSource dataSource = DatabaseConfig.createDataSource(context);

                // 6. Enregistrer le DataSource
                spring.getBeanFactory().registerSingleton("dataSource", dataSource);

                // 7. Préparer les propriétés JPA
                Map<String, Object> properties = new HashMap<>();

                properties.put("entity.package", entityPackage);
                properties.put("repository.package", repositoryPackage);

                String ddlAuto = context.getInitParameter("jpa.ddl-auto");

                String showSql = context.getInitParameter("jpa.show-sql");

                properties.put("jpa.ddl-auto", ddlAuto != null ? ddlAuto : "none");

                properties.put("jpa.show-sql", showSql != null ? showSql : "false");

                // 8. Ajouter les propriétés à Spring
                spring.getEnvironment().getPropertySources()
                        .addFirst(new MapPropertySource("frameworkJpaProperties", properties));

                // 9. Enregistrer la configuration JPA
                spring.register(JpaConfig.class);

                System.out.println("Configuration JPA en cours...");
            }

            // 10. Initialiser Spring
            spring.refresh();

            // 11. Construire les mappings
            HashMap<UtilMethode, Mapping> urlMapping = new HashMap<>();

            Utilitaire.getUrlAndMethod(pack, urlMapping);

            // 12. Enregistrer les paramètres du framework
            context.setAttribute(
                    "viewPrefix",
                    context.getInitParameter("viewPrefix"));

            context.setAttribute(
                    "viewSuffix",
                    context.getInitParameter("viewSuffix"));

            context.setAttribute("urlMapping", urlMapping);

            context.setAttribute("springContext", spring);

            System.out.println("Framework initialise avec succes");

        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de l'initialisation du framework", e);
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {

        Object springContext = sce.getServletContext().getAttribute("springContext");

        if (springContext instanceof AnnotationConfigApplicationContext spring) {
            spring.close();
        }
    }
}