package com.tsTech.practice.IMS_v2.security.dto.response;

/// /////////////////////////////////////////////
//
// Name: Login Response
//
// Description:
//
// Version history:
//
// v1.1 || type : Change || Dec 01, 2026 || TaukirS (ER 1023 - spring security setup coding)

/// /////////////////////////////////////////////

public record LoginResponse(
        Long id,
        String email,
        String name,
        String role,
        String accessToken
) {
}
