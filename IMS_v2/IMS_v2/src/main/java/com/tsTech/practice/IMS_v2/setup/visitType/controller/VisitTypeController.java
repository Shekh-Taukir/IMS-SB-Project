package com.tsTech.practice.IMS_v2.setup.visitType.controller;

import com.tsTech.practice.IMS_v2.setup.visitType.dto.request.VisitTypeRequest;
import com.tsTech.practice.IMS_v2.setup.visitType.dto.response.VisitTypeResponse;
import com.tsTech.practice.IMS_v2.setup.visitType.service.VisitTypeService;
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
// Name: Visit Type Controller
//
// Description:
//
// Version history:
//
// v1.1 || type : Change || Aug 15, 2026 || TaukirS (ER 1012 - visit type entity code)
// v1.1 || type : Change || Dec 03, 2026 || TaukirS (ER 1025 - swagger integration for api docs)
// v1.1 || type : Change || Dec 04, 2026 || TaukirS (ER 1026 - role based authentication setup)

/// //////////////////////////////////////////

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/visit-type")
//Dec 03, 2026 TaukirS (ER 1025 - swagger integration for api docs)
@Tag(
        name = "Visit Type Management",
        description = "Endpoints for creating, updating, and retrieving visit types"
)
public class VisitTypeController {

    private final VisitTypeService visitTypeService;
    private static final String ID_URL = "/{id}";

    @PostMapping("")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<VisitTypeResponse> createVisitType(@Valid @RequestBody VisitTypeRequest request) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(visitTypeService.createVisitType(request));
    }

    @GetMapping(ID_URL)
    @PreAuthorize("hasAnyRole('FRONT_DESK', 'CLINICAL_STAFF', 'DOCTOR', 'ADMIN')")
    public ResponseEntity<VisitTypeResponse> getVisitTypeById(@PathVariable("id") Long visitTypeId) {
        return ResponseEntity.ok(visitTypeService.getVisitTypeById(visitTypeId));
    }

    @GetMapping("")
    @PreAuthorize("hasAnyRole('FRONT_DESK', 'CLINICAL_STAFF', 'DOCTOR', 'ADMIN')")
    public ResponseEntity<List<VisitTypeResponse>> getVisitTypeList() {
        return ResponseEntity.ok(visitTypeService.getVisitTypeList());
    }

    @PutMapping(ID_URL)
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<VisitTypeResponse> updateVisitType(@PathVariable("id") Long visitTypeId, @Valid @RequestBody VisitTypeRequest request) {
        return ResponseEntity.ok(visitTypeService.updateVisitType(visitTypeId, request));
    }

    @DeleteMapping(ID_URL)
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<Void> deleteVisitType(@PathVariable("id") Long visitTypeId) {
        visitTypeService.deleteVisitType(visitTypeId);
        return ResponseEntity
                .noContent()
                .build();
    }

    @PatchMapping(ID_URL)
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<VisitTypeResponse> patchUpdateVisitType(@PathVariable("id") Long visitTypeId, @RequestBody Map<String, Object> patchData) {
        return ResponseEntity.ok(visitTypeService.patchUpdateVisitType(visitTypeId, patchData));
    }
}
