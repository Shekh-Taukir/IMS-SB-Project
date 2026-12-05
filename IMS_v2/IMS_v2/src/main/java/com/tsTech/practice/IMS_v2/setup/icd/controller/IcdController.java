package com.tsTech.practice.IMS_v2.setup.icd.controller;

import com.tsTech.practice.IMS_v2.setup.icd.dto.request.IcdBulkRequest;
import com.tsTech.practice.IMS_v2.setup.icd.dto.request.IcdRequest;
import com.tsTech.practice.IMS_v2.setup.icd.dto.response.IcdResponse;
import com.tsTech.practice.IMS_v2.setup.icd.dto.response.IcdSearchResponse;
import com.tsTech.practice.IMS_v2.setup.icd.service.IcdService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/// //////////////////////////////////////////
//
// Name: Icd Controller
//
// Description:
//
// Version history:
//
// v1.1 || type : Change || Aug 17, 2026 || TaukirS (ER 1014 - icd entity setup coding)
// v1.2 || type : Change || Aug 22, 2026 || TaukirS (ER 1016 - diagnosis entity coding)
// v1.3 || type : Change || Dec 03, 2026 || TaukirS (ER 1025 - swagger integration for api docs)
// v1.4 || type : Change || Dec 04, 2026 || TaukirS (ER 1026 - role based authentication setup)

/// //////////////////////////////////////////

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/icd")
//Dec 03, 2026 TaukirS (ER 1025 - swagger integration for api docs)
@Tag(
        name = "ICD Management",
        description = "Endpoints for creating, updating, and retrieving ICDs"
)
public class IcdController {

    private final IcdService icdService;
    private static final String ID_URL = "/{id}";

    @PostMapping("")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<IcdResponse> createIcd(@Valid @RequestBody IcdRequest request) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(icdService.createIcd(request));
    }

    @PostMapping("/json_bulk")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<List<IcdResponse>> createIcdByJsonList(@Valid @RequestBody IcdBulkRequest request) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(icdService.createIcdByJsonList(request));
    }

    @GetMapping(ID_URL)
    @PreAuthorize("hasAnyRole('FRONT_DESK', 'CLINICAL_STAFF', 'DOCTOR', 'ADMIN')")
    public ResponseEntity<IcdResponse> getIcdById(@PathVariable("id") Long icdId) {
        return ResponseEntity.ok(icdService.getIcdById(icdId));
    }

    @GetMapping()
    @PreAuthorize("hasAnyRole('FRONT_DESK', 'CLINICAL_STAFF', 'DOCTOR', 'ADMIN')")
    public ResponseEntity<List<IcdResponse>> getIcdList(@RequestParam(required = false) String keyword) {
        return ResponseEntity.ok(icdService.getIcdList(keyword));
    }

    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('FRONT_DESK', 'CLINICAL_STAFF', 'DOCTOR', 'ADMIN')")
    public ResponseEntity<List<IcdSearchResponse>> getIcdListBySearch(@RequestParam(required = false) String keyword) {
        return ResponseEntity.ok(icdService.getIcdListBySearch(keyword));
    }

    @PutMapping(ID_URL)
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<IcdResponse> updateIcd(@PathVariable("id") Long icdId, @Valid @RequestBody IcdRequest request) {
        return ResponseEntity.ok(icdService.updateIcd(icdId, request));
    }

    @PatchMapping("/expire" + ID_URL)
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<IcdResponse> expiryIcdById(@PathVariable("id") Long icdId) {
        return ResponseEntity.ok(icdService.expiryIcdById(icdId));
    }

    @PatchMapping(ID_URL)
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<IcdResponse> patchUpdateIcdById(@PathVariable("id") Long icdId, @RequestBody Map<String, Object> patchData) {
        return ResponseEntity.ok(icdService.patchUpdateIcdById(icdId, patchData));
    }
}
