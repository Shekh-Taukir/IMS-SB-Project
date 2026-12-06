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
// v1.1 || type : Change || Nov 24, 2026 || TaukirS (ER 1025 - swagger integration for api docs)
// v1.2 || type : Change || Dec 05, 2026 || TaukirS (ER 1026 - role based authentication setup)
// v1.3 || type : Change || Dec 06, 2026 || TaukirS (ER 1028 - dockerize the project)
// v1.4 || type : Change || Dec 06, 2026 || TaukirS (ER 1029 - add a ping api)
/// /////////////////////////////////////////////

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Prod Ready IMS",
                version = "2.25",
                //Dec 06, 2026 TaukirS (ER 1029 - add a ping api) - added source code reference to description
                //Dec 05, 2026 TaukirS (ER 1026 - role based authentication setup) - updated the description to show the list of roles and its access.
                description = """
                        API Documentation for the IMS V2 System.
                        
                        🔗 **Source Code:** [View on GitHub](https://github.com/Shekh-Taukir/IMS-practice-SB-Project)
                        
                        > **Note:** Hosted on Render's free tier—if the first request takes ~30–50 seconds, the server is waking up from sleep.
                        
                        ### 📂 API Groups
                        Use the **Select a definition** dropdown in the top-right corner to switch between modules:
                        * **1. Core IMS APIs** – Authentication, Patients, Cases, and Insurance
                        * **2. Visit Note (VN) APIs** – Clinical notes, Diagnoses, Careplans, and Lab Orders
                        * **3. Setup APIs** – Providers, Offices, Visit Types, and Master Data
                        
                        ### 🔐 Authentication
                        1. Call the login endpoint under **Authentication** to get a JWT token.
                        2. Click the **Authorize** button (top right) and paste your token.
                        
                        ### 🛡️ Role-Based Access Control (RBAC)
                         Role | Access Scope | Demo Login (Email / Password) |
                                | :--- | :--- | :--- |
                                | **`FRONT_DESK`** | Patient registration, Cases, and Insurance management | `frontdesk@ims.com` / `Pass@123` |
                                | **`CLINICAL_STAFF`** | Pre-visit vitals, intake notes, and drafting lab orders | `nurse@ims.com` / `Pass@123` |
                                | **`DOCTOR`** | Full clinical access: Diagnoses, Careplans, and signing Visit Notes | `doctor@ims.com` / `Pass@123` |
                                | **`ADMIN`** | Master data setup (Offices, Providers, ICD Codes) & patient overrides | `admin@ims.com` / `Pass@123` |
                        """
        ),
        servers = {
                //Dec 06, 2026 TaukirS (ER 1028 - dockerize the project) - added a production server in the server list
                @Server(url = "https://ims-practice-sb-project.onrender.com", description = "Production Server"),
                @Server(url = "http://localhost:9081", description = "Local Development Server"),
                //Dec 06, 2026 TaukirS (ER 1028 - dockerize the project)
                @Server(url = "http://localhost:9083", description = "Docker Development Server")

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
