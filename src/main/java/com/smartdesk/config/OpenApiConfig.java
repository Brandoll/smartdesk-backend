package com.smartdesk.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI/Swagger configuration for automatic API documentation.
 * Configures JWT Bearer token authentication scheme for all secured endpoints.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI smartDeskOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("SmartDesk API")
                        .description("SaaS multi-tenant platform for intelligent enterprise ticket management")
                        .version("v0.1.0")
                        .contact(new Contact()
                                .name("SmartDesk Team")
                                .email("support@smartdesk.com"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT"))
                )
                .components(new Components()
                        .addSecuritySchemes("bearerAuth",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("Enter your JWT token")
                        )
                );
    }

}
