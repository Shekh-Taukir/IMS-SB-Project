package com.tsTech.practice.IMS_v2.security.service;

import com.tsTech.practice.IMS_v2.security.dto.request.LoginRequest;
import com.tsTech.practice.IMS_v2.security.dto.response.LoginResponse;
import com.tsTech.practice.IMS_v2.security.entity.UserMst;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/// /////////////////////////////////////////////
//
// Name: Auth Service
//
// Description:
//
// Version history:
//
// v1.1 || type : Change || Dec 01, 2026 || TaukirS (ER 1023 - spring security setup coding)

/// /////////////////////////////////////////////

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public LoginResponse loginUser(LoginRequest request) {
        log.debug("loginUser | login requested for email: {}", request.email());
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        log.debug("loginUser | login finished for email: {}", request.email());
        UserMst user = (UserMst) authentication.getPrincipal();

        String accessToken = jwtService.generateAccessToken(user);

        return new LoginResponse(
                user.getId(), user.getEmail(), user.getName(),
                user.getRole(), accessToken
        );
    }
}
