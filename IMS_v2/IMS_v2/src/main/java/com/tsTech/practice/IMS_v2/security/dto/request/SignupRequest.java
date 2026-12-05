package com.tsTech.practice.IMS_v2.security.dto.request;

import com.tsTech.practice.IMS_v2.security.enums.Role;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/// /////////////////////////////////////////////
//
// Name: Signup Request
//
// Description:
//
// Version history:
//
// v1.1 || type : Change || Dec 01, 2026 || TaukirS (ER 1023 - spring security setup coding)
// v1.2 || type : Change || Dec 04, 2026 || TaukirS (ER 1026 - role based authentication setup)

/// /////////////////////////////////////////////

public record SignupRequest(
        @Email
        @NotBlank(message = "Email cannot be blank")
        String email,

        @NotBlank(message = "Name cannot be blank")
        String name,

        @NotBlank(message = "Password cannot be blank")
        String password,

        //Dec 04, 2026 TaukirS (ER 1026 - role based authentication setup) changed from role of type String to ROLE enum
        @Enumerated(EnumType.STRING)
        @NotNull(message = "Role cannot be blank")
        Role role
) {
}
