package com.ns.server.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * Application Configuration
 * Configures beans and application settings
 */
@Configuration
public class AppConfig {
    
    /**
     * Configure RestTemplate for HTTP communication
     */
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
