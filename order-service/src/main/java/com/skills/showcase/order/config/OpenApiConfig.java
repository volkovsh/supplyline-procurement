package com.skills.showcase.order.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI supplyLineRequisitionsOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("SupplyLine — заявки на снабжение")
                        .description(
                                "Оформление заявок на расходники и мелкую номенклатуру для офиса. "
                                        + "События публикуются в Kafka для склада, ERP или внешнего поставщика.")
                        .version("1.0"));
    }
}
