package com.skills.showcase.user.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI supplyLineIdentityOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("SupplyLine — профили и доступ")
                        .description(
                                "Регистрация и аутентификация сотрудников, JWT, профили участников закупок. "
                                        + "События регистрации уходят в RabbitMQ для CRM и онбординга.")
                        .version("1.0"));
    }
}
