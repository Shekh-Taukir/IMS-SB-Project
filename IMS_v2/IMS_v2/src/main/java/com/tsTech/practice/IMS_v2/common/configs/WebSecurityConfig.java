package com.tsTech.practice.IMS_v2.common.configs;

import com.tsTech.practice.IMS_v2.security.filter.JwtAuthFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/// //////////////////////////////////////////
//
// Name: Web Security Config
//
// Description:
//
// Version history:
//
// v1.1 || type : Change || Dec 01, 2026 || TaukirS (ER 1023 - spring security setup coding)
// v1.2 || type : Change || Dec 03, 2026 || TaukirS (ER 1025 - swagger integration for api docs)
// v1.3 || type : Change || Dec 04, 2026 || TaukirS (ER 1026 - role based authentication setup)
// v1.4 || type : Change || Dec 06, 2026 || TaukirS (ER 1029 - add a ping api)

/// /////////////////////////////////////////////

@Configuration
@EnableWebSecurity
@EnableMethodSecurity   //Dec 04, 2026 TaukirS (ER 1026 - role based authentication setup)
@RequiredArgsConstructor
public class WebSecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;
    private static final String[] publicRoutes = {
            "/error/**",
            "/v1/auth/**",
            //Start Dec 03, 2026 TaukirS (ER 1025 - swagger integration for api docs)
            "/v3/api-docs/**",
            "/swagger-ui/**",
            "/swagger-ui.html",
            //End Dec 03, 2026 TaukirS (ER 1025 - swagger integration for api docs)
            //Dec 06, 2026 TaukirS (ER 1029 - add a ping api)
            "/v1/user/ping"
    };

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) {
        httpSecurity
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(publicRoutes).permitAll()
                        .anyRequest().authenticated()
                )

                .csrf(csrf -> csrf.disable())
//                .formLogin(Customizer.withDefaults()) //NOTE: This has to be uncommented, when requires default form login
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return httpSecurity.build();
    }

    @Bean
    AuthenticationManager authenticationManager(AuthenticationConfiguration config) {
        return config.getAuthenticationManager();
    }
}
