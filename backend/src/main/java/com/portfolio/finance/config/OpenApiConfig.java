package com.portfolio.finance.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI financeOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("Finance Tracker API")
                .version("1.0.0")
                .description("REST API for personal finance transactions, balances and dashboard statistics.")
                .license(new License().name("MIT")));
    }
}
