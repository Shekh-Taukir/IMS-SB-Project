package com.tsTech.practice.IMS_v2.security.controller;

import com.tsTech.practice.IMS_v2.security.dto.request.LoginRequest;
import com.tsTech.practice.IMS_v2.security.dto.request.SignupRequest;
import com.tsTech.practice.IMS_v2.security.dto.response.LoginResponse;
import com.tsTech.practice.IMS_v2.security.dto.response.UserMstResponse;
import com.tsTech.practice.IMS_v2.security.service.AuthService;
import com.tsTech.practice.IMS_v2.security.service.UserMstService;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Arrays;


/// /////////////////////////////////////////////
//
// Name: Auth Controller
//
// Description:
//
// Version history:
//
// v1.1 || type : Change || Dec 01, 2026 || TaukirS (ER 1023 - spring security setup coding)
// v1.2 || type : Change || Dec 02, 2026 || TaukirS (ER 1024 - refresh token and sessions and security authentication)
// v1.3 || type : Change || Dec 03, 2026 || TaukirS (ER 1025 - swagger integration for api docs)
// v1.4 || type : Change || Dec 07, 2026 || TaukirS (ER 1029 - add a ping api)

/// /////////////////////////////////////////////

@RestController
@RequestMapping("/v1/auth")
@RequiredArgsConstructor
//Dec 07, 2026 TaukirS (ER 1029 - add a ping api) - need to hide the authentication icon for authentication controller apis
@SecurityRequirements
//Dec 03, 2026 TaukirS (ER 1025 - swagger integration for api docs)
@Tag(
        name = "Authentication",
        description = "Endpoints for signup, login, logout, and refresh token apis"
)
public class AuthController {
    private final UserMstService userService;
    private final AuthService authService;

    @PostMapping("/signup")
    public ResponseEntity<UserMstResponse> signupUser(@Valid @RequestBody SignupRequest request) {
        return ResponseEntity.ok(userService.signupUser(request));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> loginUser(@Valid @RequestBody LoginRequest request, HttpServletResponse servletResponse) {
        LoginResponse response = authService.loginUser(request);

        //Start Dec 02, 2026 TaukirS (ER 1024 - refresh token and sessions and security authentication)
        Cookie cookie = new Cookie("refreshToken", response.refreshToken());
        cookie.setHttpOnly(true);
        cookie.setSecure(true);
        cookie.setPath("/v1/auth");

        servletResponse.addCookie(cookie);
        //End Dec 02, 2026 TaukirS (ER 1024 - refresh token and sessions and security authentication)
        return ResponseEntity.ok(response);
    }

    //Start Dec 02, 2026 TaukirS (ER 1024 - refresh token and sessions and security authentication)
    @PostMapping("/refresh-token")
    public ResponseEntity<LoginResponse> refreshToken(HttpServletRequest servletRequest) {
        String refreshToken = getRefreshTokenFromReq(servletRequest);
        LoginResponse response = authService.refreshToken(refreshToken);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest servletRequest, HttpServletResponse servletResponse) {
        String refreshToken = getRefreshTokenFromReq(servletRequest);
        authService.logout(refreshToken);

        //Need to remove the refresh token cookie from cookies list with aging 0
        Cookie cookie = new Cookie("refreshToken", "");
        cookie.setHttpOnly(true);
        cookie.setSecure(true);
        cookie.setPath("/v1/auth");
        cookie.setMaxAge(0);

        servletResponse.addCookie(cookie);

        return ResponseEntity.noContent().build();
    }

    private String getRefreshTokenFromReq(HttpServletRequest servletRequest) {
        Cookie[] cookies = servletRequest.getCookies();
        if (cookies == null)
            throw new AuthenticationServiceException("Refresh token not present in cookies");

        return Arrays.stream(cookies)
                     .filter(cookie -> cookie.getName().equals("refreshToken"))
                     .map(Cookie::getValue)
                     .findFirst()
                     .orElseThrow(() -> new AuthenticationServiceException("Refresh token not found in cookies."));
    }
    //End Dec 02, 2026 TaukirS (ER 1024 - refresh token and sessions and security authentication)
}
