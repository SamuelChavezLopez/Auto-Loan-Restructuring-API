package com.autoloan.config;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI apiInfo() {
        return new OpenAPI()
                .info(new Info()
                .title("Auto Loan Restructuring API")
                .version("1.0.0")
                .description("API para evaluación de reestructura de crédito automotriz"));
    }
}