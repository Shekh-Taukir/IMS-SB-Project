package com.tsTech.practice.IMS_v2.security.service;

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

/// //////////////////////////////////////////

@Slf4j
@Service
@RequiredArgsConstructor
public class JwtService {

    @Value("${jwt.secretKey}")
    private String jwtSecretKey;

    public String generateAccessToken(UserMst user) {
        log.debug("JwtService | Generating access token for userid: {}", user.getId());

        return Jwts.builder()
                   .subject(String.valueOf(user.getId()))
                   .claim("role", user.getRole())
                   .issuedAt(new Date())
                   .expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 5)) //expiry in 5 mins
                   .signWith(getSecretKey())
                   .compact();
    }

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
