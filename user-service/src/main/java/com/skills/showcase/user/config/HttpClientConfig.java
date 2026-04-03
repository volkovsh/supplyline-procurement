package com.skills.showcase.user.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class HttpClientConfig {

    @Bean
    public WebClient orderWebClient(@Value("${supplyline.requisitions.base-url}") String baseUrl) {
        return WebClient.builder().baseUrl(baseUrl).build();
    }

    @Bean
    public RestTemplate orderRestTemplate(RestTemplateBuilder builder, @Value("${supplyline.requisitions.base-url}") String baseUrl) {
        return builder.rootUri(baseUrl).build();
    }
}
