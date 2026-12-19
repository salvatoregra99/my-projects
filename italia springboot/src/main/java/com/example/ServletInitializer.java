package com.example;

import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

/**
 * Avvio dell'applicazione dentro un Tomcat esterno (deploy del war).
 *
 * Con {@code mvn spring-boot:run} o {@code java -jar} l'applicazione parte dal
 * {@code main} di {@link ItaliaApplication}, che avvia il Tomcat incorporato.
 * Un Tomcat esterno invece non chiama alcun {@code main}: all'avvio del war
 * cerca le classi che implementano {@code WebApplicationInitializer}, e
 * {@link SpringBootServletInitializer} e' quella che costruisce il contesto
 * Spring. Senza questa classe il war si installa ma Spring non parte, e
 * ogni URL dei controller risponde 404.
 *
 * Va in coppia, nel pom, con il packaging {@code war} e con
 * {@code spring-boot-starter-tomcat} in scope {@code provided}, perche' il
 * Tomcat esterno porta gia' il proprio.
 */
public class ServletInitializer extends SpringBootServletInitializer {

    /**
     * Indica a Spring Boot quale classe di configurazione usare: la stessa
     * annotata con {@code @SpringBootApplication}.
     */
    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        return application.sources(ItaliaApplication.class);
    }

}
