package com.tsTech.practice.IMS_v2.security.service.internal;

import com.tsTech.practice.IMS_v2.security.entity.UserMst;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/// //////////////////////////////////////////
//
// Name: Jwt Service
//
// Description:
//
// Version history:
//
// v1.1 || type : Change || Dec 02, 2026 || TaukirS (ER 1023 - spring security setup coding)
// v1.2 || type : Change || Dec 02, 2026 || TaukirS (ER 1024 - refresh token and sessions and security authentication)

/// //////////////////////////////////////////

@Slf4j
@Service
@RequiredArgsConstructor
public class JwtService {

    @Value("${jwt.secretKey}")
    private String jwtSecretKey;
    private static final int ACCESS_TOKEN_EXP_TIME_IN_MILLI = 1000 * 60 * 5; //5 mins
    private static final int REFRESH_TOKEN_EXP_TIME_IN_MILLI = 1000 * 60 * 30; //30 mins

    public String generateAccessToken(UserMst user) {
        log.debug("JwtService | Generating access token for userid: {}", user.getId());

        return Jwts.builder()
                   .subject(String.valueOf(user.getId()))
                   .claim("role", user.getRole())
                   .issuedAt(new Date())
                   .expiration(new Date(System.currentTimeMillis() + ACCESS_TOKEN_EXP_TIME_IN_MILLI)) //expiry in 5 mins
                   .signWith(getSecretKey())
                   .compact();
    }

    //Start Dec 02, 2026 TaukirS (ER 1024 - refresh token and sessions and security authentication)
    public String generateRefreshToken(UserMst user) {
        log.debug("JwtService | Generating refresh token for userid: {}", user.getId());

        return Jwts.builder()
                   .subject(String.valueOf(user.getId()))
                   .issuedAt(new Date())
                   .expiration(new Date(System.currentTimeMillis() + REFRESH_TOKEN_EXP_TIME_IN_MILLI)) //expiry in 30 mins
                   .signWith(getSecretKey())
                   .compact();
    }
    //End Dec 02, 2026 TaukirS (ER 1024 - refresh token and sessions and security authentication)

    public Long getUserIdFromToken(String token) {
        log.debug("JwtService | Parsing token...");
        Claims claims = Jwts.parser()
                            .verifyWith(getSecretKey())
                            .build()
                            .parseSignedClaims(token)
                            .getPayload();

        return Long.valueOf(
                claims.getSubject()
        );
    }

    private SecretKey getSecretKey() {
        return Keys.hmacShaKeyFor(jwtSecretKey.getBytes(StandardCharsets.UTF_8));
    }
}
