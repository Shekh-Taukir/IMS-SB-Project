package com.tsTech.practice.IMS_v2.visitNote.vnLabOrder.controller;

import com.tsTech.practice.IMS_v2.visitNote.vnLabOrder.dto.request.VnLabOrderIcdMapRequest;
import com.tsTech.practice.IMS_v2.visitNote.vnLabOrder.dto.response.VnLabOrderIcdMapResponse;
import com.tsTech.practice.IMS_v2.visitNote.vnLabOrder.service.VnLabOrderIcdMapService;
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
// Name: Vn Lab Order Icd Map Controller
//
// Description:
//
// Version history:
//
// v1.1 || type : Change || Sep 11, 2026 || TaukirS (ER 1022 - vn lab order icd map entity coding)
// v1.1 || type : Change || Dec 03, 2026 || TaukirS (ER 1025 - swagger integration for api docs)
// v1.1 || type : Change || Dec 05, 2026 || TaukirS (ER 1026 - role based authentication setup)

/// //////////////////////////////////////////

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/vn-labOrder/{vnLabOrderId}/icd-map")
//Dec 03, 2026 TaukirS (ER 1025 - swagger integration for api docs)
@Tag(
        name = "Visit Note Lab Order ICDs Management",
        description = "Endpoints for creating, updating, and retrieving of icd maps that are added in visit-note's lab order"
)
public class VnLabOrderIcdMapController {

    private final VnLabOrderIcdMapService service;

    @PostMapping("")
    @PreAuthorize("hasAnyRole('CLINICAL_STAFF', 'DOCTOR')")
    public ResponseEntity<List<VnLabOrderIcdMapResponse>> createVnLabOrderIcdMap(@PathVariable Long vnLabOrderId, @Valid @RequestBody VnLabOrderIcdMapRequest request) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(service.createVnLabOrderIcdMap(vnLabOrderId, request));
    }

    @GetMapping("")
    @PreAuthorize("hasAnyRole('CLINICAL_STAFF', 'DOCTOR', 'ADMIN')")
    public ResponseEntity<List<VnLabOrderIcdMapResponse>> getVnLabOrderIcdMapList(@PathVariable Long vnLabOrderId) {
        return ResponseEntity.ok(service.getVnLabOrderIcdMapList(vnLabOrderId));
    }

    @PutMapping("")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<List<VnLabOrderIcdMapResponse>> updateVnLabOrderIcdMapById(@PathVariable Long vnLabOrderId, @Valid @RequestBody VnLabOrderIcdMapRequest request) {
        return ResponseEntity.ok(service.updateVnLabOrderIcdMapById(vnLabOrderId, request));
    }

    @DeleteMapping("")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<Void> deleteVnLabOrderIcdMap(@PathVariable Long vnLabOrderId) {
        service.deleteVnLabOrderIcdMap(vnLabOrderId);
        return ResponseEntity.noContent().build();
    }
}
