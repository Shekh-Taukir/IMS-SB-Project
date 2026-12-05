package com.tsTech.practice.IMS_v2.visitNote.vnCareplan.controller;

import com.tsTech.practice.IMS_v2.visitNote.vnCareplan.dto.request.VnCareplanPatchRequest;
import com.tsTech.practice.IMS_v2.visitNote.vnCareplan.dto.request.VnCareplanIcdMapRequest;
import com.tsTech.practice.IMS_v2.visitNote.vnCareplan.dto.response.VnCareplanIcdMapResponse;
import com.tsTech.practice.IMS_v2.visitNote.vnCareplan.service.VnCareplanIcdMapService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/// //////////////////////////////////////////
//
// Name: Vn Careplan ICD Map Controller
//
// Description:
//
// Version history:
//
// v1.1 || type : Change || Sep 08, 2026 || TaukirS (ER 1021 - vn careplan icd map entity coding)
// v1.1 || type : Change || Dec 03, 2026 || TaukirS (ER 1025 - swagger integration for api docs)
// v1.3 || type : Change || Dec 05, 2026 || TaukirS (ER 1026 - role based authentication setup)

/// //////////////////////////////////////////

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/vn-careplan/{vnCareplanId}/icd-map")
//Dec 03, 2026 TaukirS (ER 1025 - swagger integration for api docs)
@Tag(
        name = "Visit Note Careplan ICDs Management",
        description = "Endpoints for creating, updating, and retrieving of icd maps that are added in visit-note's careplan"
)
public class VnCareplanIcdMapController {

    private final VnCareplanIcdMapService service;

    @PostMapping("")
    @PreAuthorize("hasAnyRole('CLINICAL_STAFF', 'DOCTOR')")
    public ResponseEntity<List<VnCareplanIcdMapResponse>> createVnCareplanIcdMap(@PathVariable Long vnCareplanId, @Valid @RequestBody VnCareplanIcdMapRequest request) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(service.createVnCareplanIcdMap(vnCareplanId, request));
    }

    @GetMapping("")
    @PreAuthorize("hasAnyRole('CLINICAL_STAFF', 'DOCTOR', 'ADMIN')")
    public ResponseEntity<List<VnCareplanIcdMapResponse>> getVnCareplanIcdMapList(@PathVariable Long vnCareplanId) {
        return ResponseEntity.ok(service.getVnCareplanIcdMapList(vnCareplanId));
    }

    @PutMapping("")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<List<VnCareplanIcdMapResponse>> updateVnCareplanIcdMapById(@PathVariable Long vnCareplanId, @Valid @RequestBody VnCareplanIcdMapRequest request) {
        return ResponseEntity.ok(service.updateVnCareplanIcdMapById(vnCareplanId, request));
    }

    @DeleteMapping("")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<Void> deleteVnCareplanIcdMap(@PathVariable Long vnCareplanId) {
        service.deleteVnCareplanIcdMap(vnCareplanId);
        return ResponseEntity.noContent().build();
    }
}
