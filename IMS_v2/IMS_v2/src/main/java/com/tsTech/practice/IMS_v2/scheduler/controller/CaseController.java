package com.tsTech.practice.IMS_v2.scheduler.controller;

import com.tsTech.practice.IMS_v2.scheduler.dto.request.CaseRequest;
import com.tsTech.practice.IMS_v2.scheduler.dto.response.CaseResponse;
import com.tsTech.practice.IMS_v2.scheduler.service.CaseService;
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
// Name: Case Controller
//
// Description:
//
// Version history:
//
// v1.1 || type : Change || Aug 16, 2026 || TaukirS (ER 1013 - case master coding)
// v1.2 || type : Change || Dec 03, 2026 || TaukirS (ER 1025 - swagger integration for api docs)
// v1.3 || type : Change || Dec 04, 2026 || TaukirS (ER 1026 - role based authentication setup)

/// //////////////////////////////////////////

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/{pat_id}/case")
//Dec 03, 2026 TaukirS (ER 1025 - swagger integration for api docs)
@Tag(
        name = "Case Management",
        description = "Endpoints for creating, updating, and retrieving patient cases"
)
public class CaseController {

    private final CaseService caseService;
    private static final String ID_URL = "/{id}";

    @PostMapping("")
    @PreAuthorize("hasAnyRole('FRONT_DESK', 'ADMIN')")
    public ResponseEntity<CaseResponse> createCase(@PathVariable("pat_id") Long patientId, @Valid @RequestBody CaseRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(caseService.createCase(patientId, request));
    }

    @GetMapping(ID_URL)
    @PreAuthorize("hasAnyRole('FRONT_DESK', 'CLINICAL_STAFF', 'DOCTOR', 'ADMIN')")
    public ResponseEntity<CaseResponse> getCaseById(@PathVariable("pat_id") Long patientId, @PathVariable("id") Long caseId) {
        return ResponseEntity.ok(caseService.getCaseById(patientId, caseId));
    }

    @GetMapping("")
    @PreAuthorize("hasAnyRole('FRONT_DESK', 'CLINICAL_STAFF', 'DOCTOR', 'ADMIN')")
    public ResponseEntity<List<CaseResponse>> getAllCases(@PathVariable("pat_id") Long patientId) {
        return ResponseEntity.ok(caseService.getAllCases(patientId));
    }

    @PutMapping(ID_URL)
    @PreAuthorize("hasAnyRole('FRONT_DESK', 'ADMIN')")
    public ResponseEntity<CaseResponse> updateCaseById(@PathVariable("pat_id") Long patientId, @PathVariable("id") Long caseId, @Valid @RequestBody CaseRequest request) {
        return ResponseEntity.ok(caseService.updateCaseById(patientId, caseId, request));
    }

    @DeleteMapping(ID_URL)
    @PreAuthorize("hasAnyRole('FRONT_DESK', 'ADMIN')")
    public ResponseEntity<Void> deleteCaseById(@PathVariable("pat_id") Long patientId, @PathVariable("id") Long caseId) {
        caseService.deleteCaseById(patientId, caseId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping(ID_URL)
    @PreAuthorize("hasAnyRole('FRONT_DESK', 'ADMIN')")
    public ResponseEntity<CaseResponse> patchCaseById(@PathVariable("pat_id") Long patientId, @PathVariable("id") Long caseId, @RequestBody Map<String, Object> patchData) {
        return ResponseEntity.ok(caseService.patchCaseById(patientId, caseId, patchData));
    }
}
