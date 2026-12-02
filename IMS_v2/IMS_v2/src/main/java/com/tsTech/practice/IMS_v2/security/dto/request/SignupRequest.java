package com.tsTech.practice.IMS_v2.security.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/// /////////////////////////////////////////////
//
// Name: Signup Request
//
// Description:
//
// Version history:
//
// v1.1 || type : Change || Dec 01, 2026 || TaukirS (ER 1023 - spring security setup coding)

/// /////////////////////////////////////////////

public record SignupRequest(
        @Email
        @NotBlank(message = "Email cannot be blank")
        String email,

        @NotBlank(message = "Name cannot be blank")
        String name,

        @NotBlank(message = "Password cannot be blank")
        String password,

        @NotBlank(message = "Role cannot be blank")
        String role
) {
}
