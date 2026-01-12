package com.pulse.wag.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins("https://localhost:3001")
                .allowedOrigins("https://localhost:3002")
                .allowedOrigins("https://unobligative-stuart-overstrong.ngrok-free.dev/")
                .allowedOrigins("https://devoted-sox-robin-helping.trycloudflare.com/")
                .allowedOrigins("https://wag-app-test.loca.lt")
                .allowedOrigins("https://employees-commitments-attractive-essays.trycloudflare.com")
                .allowedOrigins("https://gold-incorporated-rebecca-prediction.trycloudflare.com")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true);
    }
}