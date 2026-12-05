package com.tsTech.practice.IMS_v2.visitNote.labOrder.controller;

import com.tsTech.practice.IMS_v2.visitNote.labOrder.dto.request.LabOrderPatchRequest;
import com.tsTech.practice.IMS_v2.visitNote.labOrder.dto.request.LabOrderRequest;
import com.tsTech.practice.IMS_v2.visitNote.labOrder.dto.response.LabOrderResponse;
import com.tsTech.practice.IMS_v2.visitNote.labOrder.service.LabOrderService;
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
// Name: LabOrder Controller
//
// Description:
//
// Version history:
//
// v1.1 || type : Change || Sep 06, 2026 || TaukirS (ER 1019 - lab order entity coding)
// v1.1 || type : Change || Dec 03, 2026 || TaukirS (ER 1025 - swagger integration for api docs)
// v1.1 || type : Change || Dec 05, 2026 || TaukirS (ER 1026 - role based authentication setup)

/// //////////////////////////////////////////

@RequiredArgsConstructor
@RestController
@RequestMapping("/v1/lab-order")
//Dec 03, 2026 TaukirS (ER 1025 - swagger integration for api docs)
@Tag(
        name = "Lab Order Management",
        description = "Endpoints for creating, updating, and retrieving lab orders of patients"
)
public class LabOrderController {

    private final LabOrderService labOrderService;
    private static final String ID_URL = "/{id}";

    @PostMapping("")
    @PreAuthorize("hasAnyRole('CLINICAL_STAFF', 'DOCTOR')")
    public ResponseEntity<LabOrderResponse> createLabOrder(@Valid @RequestBody LabOrderRequest request) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(labOrderService.createLabOrder(request));
    }

    @GetMapping(ID_URL)
    @PreAuthorize("hasAnyRole('CLINICAL_STAFF', 'DOCTOR', 'ADMIN')")

    public ResponseEntity<LabOrderResponse> getLabOrderById(@PathVariable("id") Long labOrderId) {
        return ResponseEntity.ok(labOrderService.getLabOrderById(labOrderId));
    }

    @GetMapping("")
    @PreAuthorize("hasAnyRole('CLINICAL_STAFF', 'DOCTOR', 'ADMIN')")
    public ResponseEntity<List<LabOrderResponse>> getLabOrderList() {
        return ResponseEntity.ok(labOrderService.getLabOrderList());
    }

    @PutMapping(ID_URL)
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<LabOrderResponse> updateLabOrderById(@PathVariable("id") Long labOrderId, @Valid @RequestBody LabOrderRequest request) {
        return ResponseEntity.ok(labOrderService.updateLabOrderById(labOrderId, request));
    }

    @DeleteMapping(ID_URL)
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<Void> deleteLabOrderById(@PathVariable("id") Long labOrderId) {
        labOrderService.deleteLabOrderById(labOrderId);
        return ResponseEntity
                .noContent()
                .build();
    }

    @PatchMapping(ID_URL)
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<LabOrderResponse> patchLabOrderById(@PathVariable("id") Long labOrderId, @RequestBody LabOrderPatchRequest request) {
        return ResponseEntity.ok(labOrderService.patchLabOrderById(labOrderId, request));
    }

}
