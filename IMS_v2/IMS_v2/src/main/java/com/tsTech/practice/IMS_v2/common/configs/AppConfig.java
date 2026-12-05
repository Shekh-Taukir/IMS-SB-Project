package com.tsTech.practice.IMS_v2.common.configs;

import org.modelmapper.ModelMapper;
import org.openapitools.jackson.nullable.JsonNullableModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/// /////////////////////////////////////////////
//
// Name: App Config class
//
// Description: Config class, to setup config beans, eg: modelMapper.
//
// Version history:
//
// v1.1 || type : Change || Jun 18, 2026 || TaukirS (ER 1001 - patient mst setup)
// v1.2 || type : Change || Aug 23, 2026 || TaukirS (ER 1016 - diagnosis entity coding)
// v1.3 || type : Change || Dec 01, 2026 || TaukirS (ER 1023 - spring security setup coding)
// v1.4 || type : Change || Dec 06, 2026 || TaukirS (ER 1027 - add auditing fields and its impl)

/// /////////////////////////////////////////////
@Configuration
//Dec 06, 2026 TaukirS (ER 1027 - add auditing fields and its impl) - added refrence to auditor aware impl, for populating createdBy and updatedBy fields
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
public class AppConfig {

    @Bean
    public ModelMapper modelMapper() {
        return new ModelMapper();
    }

    //Start Aug 23, 2026 TaukirS (ER 1016 - diagnosis entity coding)
    @Bean
    public JsonNullableModule jsonNullableModule() {
        return new JsonNullableModule();
    }
    //End Aug 23, 2026 TaukirS (ER 1016 - diagnosis entity coding)

    //Start Dec 01, 2026 TaukirS (ER 1023 - spring security setup coding)
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    //End Dec 01, 2026 TaukirS (ER 1023 - spring security setup coding)
}
