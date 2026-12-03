package com.tsTech.practice.IMS_v2.common.configs;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

/// //////////////////////////////////////////
//
// Name: Swagger Config
//
// Description:
//
// Version history:
//
// v1.1 || type : Change || Nov 24, 2026 || TaukirS (ER 107 - authorization system and swagger integration)

/// /////////////////////////////////////////////

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Prod Ready IMS",
                version = "2.25",
                description = """
                        API Documentation for the IMS V2 System.
                        
                        ### 📂 API Groups
                        Use the **Select a definition** dropdown in the top-right corner to switch between modules:
                        * **1. Core IMS APIs** – Authentication, Patients, Cases, and Insurance
                        * **2. Visit Note (VN) APIs** – Clinical notes, Diagnoses, Careplans, and Lab Orders
                        * **3. Setup APIs** – Providers, Offices, Visit Types, and Master Data
                        
                        ### 🔐 Authentication
                        1. Call the login endpoint under **Authentication** to get a JWT token.
                        2. Click the **Authorize** button (top right) and paste your token.
                        """
        ),
        servers = {
                @Server(url = "http://localhost:9081", description = "Local Development Server")
        },
        security = @SecurityRequirement(name = "bearerAuth")
)
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT"
)
public class SwaggerConfig {

    private String[] visitNotePaths = {
            "/v1/visit/**",
            "/v1/patient/*/visit/**",
            "/v1/vn-labOrder/**",
            "/v1/vn-careplan/**",
            "/v1/lab-order/**",
            "/v1/diagnosis/**"
    };
    private String[] setupPaths = {
            "/v1/provider/**",
            "/v1/office/**",
            "/v1/careplan/**",
            "/v1/visit-type/**",
            "/v1/icd/**"
    };

    @Bean
    public GroupedOpenApi publicApi() {
        String[] allExcludedPaths = Stream.concat(
                Arrays.stream(visitNotePaths),  //moved provider, office, and icd group to setup group
                Arrays.stream(setupPaths)       //moved visitnote paths to vn group
        ).toArray(String[]::new);

        return GroupedOpenApi.builder()
                             .group("1. Core IMS APIs")
                             .pathsToExclude(allExcludedPaths)
                             .addOpenApiCustomizer(openApi -> openApi
                                     .getInfo()
                                     .setTitle("Core IMS APIs")
                             )
                             .build();
    }

    @Bean
    public GroupedOpenApi visitNoteApi() {
        return GroupedOpenApi.builder()
                             .group("2. Visit Note (VN) APIs")
                             .pathsToMatch(visitNotePaths)
                             .addOpenApiCustomizer(openApi -> openApi
                                     .getInfo()
                                     .setTitle("Visit Note (VN)")
                             )
                             .build();
    }

    @Bean
    public GroupedOpenApi setupApi() {
        return GroupedOpenApi.builder()
                             .group("3. Setup APIs")
                             .pathsToMatch(setupPaths)
                             .addOpenApiCustomizer(openApi -> openApi
                                     .getInfo()
                                     .setTitle("Setup APIs")
                             )
                             .build();
    }
}
