package com.lucasgrf.notificationservice.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Notification Service API")
                        .version("1.0")
                        .description("Async RabbitMQ consumer (order.created.queue) sending Thymeleaf HTML order confirmation emails via SMTP / MailHog.")
                        .license(new License().name("MIT").url("https://opensource.org/licenses/MIT")));
    }
}
