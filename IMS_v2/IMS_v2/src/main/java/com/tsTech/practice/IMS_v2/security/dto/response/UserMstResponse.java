package com.tsTech.practice.IMS_v2.security.dto.response;

/// /////////////////////////////////////////////
//
// Name: User Mst Response
//
// Description:
//
// Version history:
//
// v1.1 || type : Change || Dec 01, 2026 || TaukirS (ER 1023 - spring security setup coding)

/// /////////////////////////////////////////////

public record UserMstResponse(
        Long id,
        String email,
        String name,
        String role,
        Boolean isActive
) {
}
