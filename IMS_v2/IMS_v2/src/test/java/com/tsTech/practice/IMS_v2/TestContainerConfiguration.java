package com.tsTech.practice.IMS_v2;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

/// //////////////////////////////////////////
//
// Name: Test Container Configuration
//
// Description:
//
// Version history:
//
// v1.1 || type : Change || Dec 14, 2026 || TaukirS (ER 1031 - unit testing for patient repository)
// /////////////////////////////////////////////

@TestConfiguration
public class TestContainerConfiguration {

    @Bean
    @ServiceConnection
    public PostgreSQLContainer postgreSQLContainer() {
        return new PostgreSQLContainer(DockerImageName.parse("postgres:17"));
    }
}
