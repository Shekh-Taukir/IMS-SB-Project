package com.tsTech.practice.IMS_v2.security.controller;

import com.tsTech.practice.IMS_v2.security.dto.request.LoginRequest;
import com.tsTech.practice.IMS_v2.security.dto.request.SignupRequest;
import com.tsTech.practice.IMS_v2.security.dto.response.LoginResponse;
import com.tsTech.practice.IMS_v2.security.dto.response.UserMstResponse;
import com.tsTech.practice.IMS_v2.security.entity.UserMst;
import com.tsTech.practice.IMS_v2.security.service.AuthService;
import com.tsTech.practice.IMS_v2.security.service.UserMstService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


/// /////////////////////////////////////////////
//
// Name: Auth Controller
//
// Description:
//
// Version history:
//
// v1.1 || type : Change || Dec 01, 2026 || TaukirS (ER 1023 - spring security setup coding)

/// /////////////////////////////////////////////

@RestController
@RequestMapping("/v1/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserMstService userService;
    private final AuthService authService;

    @PostMapping("/signup")
    public ResponseEntity<UserMstResponse> signupUser(@Valid @RequestBody SignupRequest request) {
        return ResponseEntity.ok(userService.signupUser(request));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> loginUser(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = authService.loginUser(request);
        return ResponseEntity.ok(response);
    }
}
