package com.tsTech.practice.IMS_v2.security.controller;

import com.tsTech.practice.IMS_v2.security.dto.response.UserMstResponse;
import com.tsTech.practice.IMS_v2.security.service.UserMstService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/// /////////////////////////////////////////////
//
// Name: User Mst Controller
//
// Description:
//
// Version history:
//
// v1.1 || type : Change || Dec 04, 2026 || TaukirS (ER 1026 - role based authentication setup)
// v1.1 || type : Change || Dec 06, 2026 || TaukirS (ER 1029 - add a ping api)

/// /////////////////////////////////////////////

@RestController
@RequestMapping("/v1/user")
@RequiredArgsConstructor
//Dec 03, 2026 TaukirS (ER 1025 - swagger integration for api docs)
@Tag(
        name = "User Management",
        description = "Endpoint for retrieving system's user"
)
public class UserMstController {

    private final UserMstService userService;

    @GetMapping("")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<List<UserMstResponse>> getUsersList() {
        return ResponseEntity.ok(userService.getUsersList());
    }

    //Start Dec 06, 2026 TaukirS (ER 1029 - add a ping api)
    @GetMapping("/ping")
    public ResponseEntity<Map<String, String>> ping() {
        return ResponseEntity.ok(Map.of("message", "pong"));
    }
    //End Dec 06, 2026 TaukirS (ER 1029 - add a ping api)
}
