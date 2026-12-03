package com.tsTech.practice.IMS_v2.security.service;

import com.tsTech.practice.IMS_v2.security.dto.request.LoginRequest;
import com.tsTech.practice.IMS_v2.security.dto.response.LoginResponse;
import com.tsTech.practice.IMS_v2.security.entity.UserMst;
import com.tsTech.practice.IMS_v2.security.service.internal.JwtService;
import com.tsTech.practice.IMS_v2.security.service.internal.SessionService;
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
// v1.2 || type : Change || Dec 02, 2026 || TaukirS (ER 1024 - refresh token and sessions and security authentication)

/// /////////////////////////////////////////////

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    //Start Dec 03, 2026 TaukirS (ER 1024 - refresh token and sessions and security authentication)
    private final UserMstService userService;
    private final SessionService sessionService;
    //End Dec 03, 2026 TaukirS (ER 1024 - refresh token and sessions and security authentication)

    @Transactional
    public LoginResponse loginUser(LoginRequest request) {
        log.debug("loginUser | login requested for email: {}", request.email());
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );
        log.debug("loginUser | login finished for email: {}", request.email());

        UserMst user = (UserMst) authentication.getPrincipal();
        String accessToken = jwtService.generateAccessToken(user);

        //Start Dec 02, 2026 TaukirS (ER 1024 - refresh token and sessions and security authentication)
        String refreshToken = jwtService.generateRefreshToken(user);

        //Dec 02, 2026 TaukirS (ER 1024 - refresh token and sessions and security authentication)
        sessionService.createNewSession(user, refreshToken);
        return setLoginResponse(user, accessToken, refreshToken);
        //End Dec 02, 2026 TaukirS (ER 1024 - refresh token and sessions and security authentication)
    }

    //Start Dec 02, 2026 TaukirS (ER 1024 - refresh token and sessions and security authentication)
    public LoginResponse refreshToken(String refreshToken) {
        log.debug("refreshToken | refreshing the access token");
        Long userId = jwtService.getUserIdFromToken(refreshToken);

        //Dec 02, 2026 TaukirS (ER 1024 - refresh token and sessions and security authentication)
        sessionService.validateRefreshToken(refreshToken);
        UserMst user = userService.loadUserById(userId);
        String accessToken = jwtService.generateAccessToken(user);

        return setLoginResponse(user, accessToken, refreshToken);
    }

    @Transactional
    public void logout(String refreshToken) {
        log.debug("logout | logging out for token : {}", refreshToken);
        if (!(refreshToken == null || refreshToken.isBlank()))
            sessionService.deleteSession(refreshToken);
    }


    private LoginResponse setLoginResponse(UserMst user, String accessToken, String refreshToken) {
        return new LoginResponse(user.getId(), user.getEmail(), user.getName(),
                user.getRole(), accessToken, refreshToken);
    }
    //End Dec 02, 2026 TaukirS (ER 1024 - refresh token and sessions and security authentication)
}
