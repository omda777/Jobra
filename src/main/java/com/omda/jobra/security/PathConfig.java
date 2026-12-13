package com.omda.jobra.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class PathConfig {

    @Bean(name = "publicPaths")
    List<String> publicPaths() {
        return List.of(
                "/api/companies",
                "/api/contacts",
                "/api/auth/login",
                "/api/auth/register",
                "/api/csrf-token",
                "/api/swagger-ui.html",
                "/swagger-ui/**",
                "/api/v3/api-docs/**",
                "/swagger-resources/**",
                "/swagger-ui.html",
                "/webjars/**");
    }

    @Bean(name = "securePaths")
    List<String> securePaths() {
        return List.of(
                "/api/**");
    }
}
