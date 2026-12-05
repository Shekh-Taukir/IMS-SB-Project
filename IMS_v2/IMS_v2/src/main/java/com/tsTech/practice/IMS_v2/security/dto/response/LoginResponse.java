package com.tsTech.practice.IMS_v2.security.dto.response;

import com.tsTech.practice.IMS_v2.security.enums.Role;

/// /////////////////////////////////////////////
//
// Name: Login Response
//
// Description:
//
// Version history:
//
// v1.1 || type : Change || Dec 01, 2026 || TaukirS (ER 1023 - spring security setup coding)
// v1.2 || type : Change || Dec 02, 2026 || TaukirS (ER 1024 - refresh token and sessions and security authentication)
// v1.2 || type : Change || Dec 04, 2026 || TaukirS (ER 1026 - role based authentication setup)

/// /////////////////////////////////////////////

public record LoginResponse(
        Long id,
        String email,
        String name,
        
        //Dec 04, 2026 TaukirS (ER 1026 - role based authentication setup)
        Role role,
        String accessToken,

        //Dec 02, 2026 TaukirS (ER 1024 - refresh token and sessions and security authentication)
        String refreshToken
) {
}
