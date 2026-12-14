
package com.campaigniq.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.security.SecurityRequirement;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI campaignIQOpenAPI() {

        return new OpenAPI()
                .info(new Info()
                        .title("CampaignIQ API")
                        .description("REST API for managing marketing campaigns, budgets, statuses, and campaign operations.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("CampaignIQ Development Team")
                                .email("support@campaigniq.com")
                        )
                )
                .components(new Components()
                        .addSecuritySchemes("basicAuth",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("basic")
                        )
                )
                .addSecurityItem(new SecurityRequirement()
                        .addList("basicAuth")
                );
    }
}
