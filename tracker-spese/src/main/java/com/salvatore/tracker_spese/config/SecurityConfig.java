package com.salvatore.tracker_spese.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Ogni richiesta richiede un utente autenticato
                .authorizeHttpRequests(auth -> auth.anyRequest().authenticated())

                // Pagina di login predefinita di Spring Security
                .formLogin(Customizer.withDefaults())

                // Configurazione del logout
                .logout(logout -> logout
                        .logoutUrl("/logout") // endpoint di logout
                        .logoutSuccessUrl("/") // dopo il logout torna alla home
                        .invalidateHttpSession(true) // invalida la sessione
                        .deleteCookies("JSESSIONID") // cancella il cookie di sessione
                )

                // CSRF attivo in modalità SPA (token nel cookie XSRF-TOKEN)
                .csrf(csrf -> csrf.spa());

        return http.build();
    }
}