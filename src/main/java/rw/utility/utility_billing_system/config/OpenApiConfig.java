package rw.utility.utility_billing_system.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.tags.Tag;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI openAPI() {
        final String securitySchemeName = "bearerAuth";
        return new OpenAPI()
                .info(new Info().title("Utility Billing System API").version("1.0.0"))
                .tags(List.of(
                        new Tag().name("NO AUTH - Authentication")
                                .description("Public signup and login. No bearer token is required."),
                        new Tag().name("ADMIN - User Management")
                                .description("Administrative user creation, listing, activation, and deactivation."),
                        new Tag().name("ADMIN / FINANCE / OPERATOR - Customer Management")
                                .description("Customer administration and review. Write actions are restricted to Admin where required."),
                        new Tag().name("ADMIN / OPERATOR / FINANCE / CUSTOMER - Meter Management")
                                .description("Meter creation, review, status control, and customer meter lookup."),
                        new Tag().name("ADMIN / OPERATOR / FINANCE - Meter Readings")
                                .description("Operator reading capture plus staff review of captured readings."),
                        new Tag().name("ADMIN / FINANCE - Tariff Configuration")
                                .description("Tariff setup and finance review."),
                        new Tag().name("ADMIN / FINANCE - Billing")
                                .description("Bill review, approval, and disapproval."),
                        new Tag().name("ADMIN / FINANCE - Payments")
                                .description("Finance/Admin payment review, pending approval listing, approval, and disapproval."),
                        new Tag().name("CUSTOMER / ADMIN / FINANCE - Customer Portal")
                                .description("Customer self-service plus authorized staff customer history review.")
                ))
                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
                .components(new Components().addSecuritySchemes(securitySchemeName,
                        new SecurityScheme()
                                .name(securitySchemeName)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}
