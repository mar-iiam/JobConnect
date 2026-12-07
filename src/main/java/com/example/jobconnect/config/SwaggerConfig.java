package com.example.jobconnect.config;

import com.example.jobconnect.service.profile.ProfileRegistrations;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.security.*;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;

@SecurityRequirements // empty = no auth required
@Configuration
public class SwaggerConfig {

    static final String REGISTER_REQUEST_SCHEMA = "RegisterRequest";
    static final String ROLE_PROPERTY = "role";

    @Bean
    public OpenAPI customOpenAPI() {

        final String securitySchemeName = "bearerAuth";

        return new OpenAPI()
                .info(new Info()
                        .title("JobConnect API")
                        .version("1.0")
                        .description("API documentation with JWT authentication")

                )
                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
                .components(new Components()
                        .addSecuritySchemes(securitySchemeName,
                                new SecurityScheme()
                                        .name(securitySchemeName)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")

                        )
                );
    }

    /**
     * Lists the roles allowed at registration in the RegisterRequest.role schema.
     * The values come from the ProfileRegistration beans (the same source AuthService
     * uses to accept or reject a role), so the docs can never drift from the code.
     */
    @Bean
    public OpenApiCustomizer registrationRolesCustomizer(ProfileRegistrations profileRegistrations) {
        return openApi -> {
            if (openApi.getComponents() == null || openApi.getComponents().getSchemas() == null) {
                return;
            }
            Schema<?> registerRequest = openApi.getComponents().getSchemas().get(REGISTER_REQUEST_SCHEMA);
            if (registerRequest == null || registerRequest.getProperties() == null) {
                return;
            }
            @SuppressWarnings("unchecked")
            Schema<String> role = (Schema<String>) registerRequest.getProperties().get(ROLE_PROPERTY);
            if (role != null) {
                role.setEnum(new ArrayList<>(profileRegistrations.roles()));
            }
        };
    }
}
