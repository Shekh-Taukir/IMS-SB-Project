package com.tsTech.practice.IMS_v2.setup.careplan.controller;

import com.tsTech.practice.IMS_v2.setup.careplan.dto.request.CareplanPatchRequest;
import com.tsTech.practice.IMS_v2.setup.careplan.dto.request.CareplanRequest;
import com.tsTech.practice.IMS_v2.setup.careplan.dto.response.CareplanResponse;
import com.tsTech.practice.IMS_v2.setup.careplan.service.CareplanService;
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
// Name: Careplan Controller
//
// Description:
//
// Version history:
//
// v1.1 || type : Change || Sep 04, 2026 || TaukirS (ER 1017 - careplan mst entity coding)
// v1.1 || type : Change || Dec 03, 2026 || TaukirS (ER 1025 - swagger integration for api docs)
// v1.1 || type : Change || Dec 04, 2026 || TaukirS (ER 1026 - role based authentication setup)
// v1.1 || type : Change || Dec 09, 2026 || TaukirS (ER 1030 - integrate ai tool for visitnote summary)

/// //////////////////////////////////////////

@RequiredArgsConstructor
@RestController
@RequestMapping("/v1/careplan")
//Dec 03, 2026 TaukirS (ER 1025 - swagger integration for api docs)
@Tag(
        name = "Careplan Management",
        description = "Endpoints for creating, updating, and retrieving careplans"
)
public class CareplanController {

    private final CareplanService careplanService;
    private static final String ID_URL = "/{id}";

    //Dec 09, 2026 TaukirS (ER 1030 - integrate ai tool for visitnote summary) - updated the authorization, that admin and doctor can add new careplans
    @PostMapping("")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<CareplanResponse> createCareplan(@Valid @RequestBody CareplanRequest request) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(careplanService.createCareplan(request));
    }

    @GetMapping(ID_URL)
    @PreAuthorize("hasAnyRole('CLINICAL_STAFF', 'DOCTOR', 'ADMIN')")
    public ResponseEntity<CareplanResponse> getCareplanById(@PathVariable("id") Long careplanId) {
        return ResponseEntity.ok(careplanService.getCareplanById(careplanId));
    }

    @GetMapping("")
    @PreAuthorize("hasAnyRole('CLINICAL_STAFF', 'DOCTOR', 'ADMIN')")
    public ResponseEntity<List<CareplanResponse>> getCareplanList() {
        return ResponseEntity.ok(careplanService.getCareplanList());
    }

    //Dec 09, 2026 TaukirS (ER 1030 - integrate ai tool for visitnote summary)
    @PutMapping(ID_URL)
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CareplanResponse> updateCareplanById(@PathVariable("id") Long careplanId, @Valid @RequestBody CareplanRequest request) {
        return ResponseEntity.ok(careplanService.updateCareplanById(careplanId, request));
    }

    //Dec 09, 2026 TaukirS (ER 1030 - integrate ai tool for visitnote summary)
    @DeleteMapping(ID_URL)
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteCareplanById(@PathVariable("id") Long careplanId) {
        careplanService.deleteCareplanById(careplanId);
        return ResponseEntity
                .noContent()
                .build();
    }

    //Dec 09, 2026 TaukirS (ER 1030 - integrate ai tool for visitnote summary)
    @PatchMapping(ID_URL)
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CareplanResponse> patchCareplanById(@PathVariable("id") Long careplanId, @RequestBody CareplanPatchRequest request) {
        return ResponseEntity.ok(careplanService.patchCareplanById(careplanId, request));
    }
}
