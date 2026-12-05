package com.tsTech.practice.IMS_v2.visitNote.vnLabOrder.controller;

import com.tsTech.practice.IMS_v2.visitNote.vnLabOrder.dto.request.VnLabOrderPatchRequest;
import com.tsTech.practice.IMS_v2.visitNote.vnLabOrder.dto.request.VnLabOrderRequest;
import com.tsTech.practice.IMS_v2.visitNote.vnLabOrder.dto.response.VnLabOrderResponse;
import com.tsTech.practice.IMS_v2.visitNote.vnLabOrder.service.VnLabOrderService;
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
// Name: VisitNote LabOrder Controller
//
// Description:
//
// Version history:
//
// v1.1 || type : Change || Sep 08, 2026 || TaukirHp (ER 1020 - vn lab order entity coding)
// v1.2 || type : Change || Sep 11, 2026 || TaukirS (ER 1020 - vn lab order entity coding)
// v1.3 || type : Change || Dec 03, 2026 || TaukirS (ER 1025 - swagger integration for api docs)
// v1.4 || type : Change || Dec 05, 2026 || TaukirS (ER 1026 - role based authentication setup)

/// //////////////////////////////////////////

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/visit/{pn_Id}/vn-labOrder")
//Dec 03, 2026 TaukirS (ER 1025 - swagger integration for api docs)
@Tag(
        name = "Visit Note Lab Order Management",
        description = "Endpoints for creating, updating, and retrieving lab orders which are linked to visit notes"
)
public class VnLabOrderController {

    private final VnLabOrderService vnLabOrderService;
    private static final String ID_URL = "/{id}";

    @PostMapping("")
    @PreAuthorize("hasAnyRole('CLINICAL_STAFF', 'DOCTOR')")
    public ResponseEntity<VnLabOrderResponse> createVnLabOrder(@PathVariable("pn_Id") Long pnId, @Valid @RequestBody VnLabOrderRequest request) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(vnLabOrderService.createVnLabOrder(pnId, request));
    }

    @GetMapping(ID_URL)
    @PreAuthorize("hasAnyRole('CLINICAL_STAFF', 'DOCTOR', 'ADMIN')")
    public ResponseEntity<VnLabOrderResponse> getVnLabOrderById(@PathVariable("pn_Id") Long pnId, @PathVariable("id") Long vnLabOrderId) {
        return ResponseEntity.ok(vnLabOrderService.getVnLabOrderById(pnId, vnLabOrderId));
    }

    @GetMapping("")
    @PreAuthorize("hasAnyRole('CLINICAL_STAFF', 'DOCTOR', 'ADMIN')")
    public ResponseEntity<List<VnLabOrderResponse>> getVnLabOrderList(@PathVariable("pn_Id") Long pnId) {
        return ResponseEntity.ok(vnLabOrderService.getVnLabOrderList(pnId));
    }

    @PutMapping(ID_URL)
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<VnLabOrderResponse> updateVnLabOrderById(@PathVariable("pn_Id") Long pnId, @PathVariable("id") Long vnLabOrderId, @Valid @RequestBody VnLabOrderRequest request) {
        return ResponseEntity.ok(vnLabOrderService.updateVnLabOrderById(pnId, vnLabOrderId, request));
    }

    @DeleteMapping(ID_URL)
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<Void> deleteVnLabOrderById(@PathVariable("pn_Id") Long pnId, @PathVariable("id") Long vnLabOrderId) {
        vnLabOrderService.deleteVnLabOrderById(pnId, vnLabOrderId);
        return ResponseEntity
                .noContent()
                .build();
    }

    @PatchMapping(ID_URL)
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<VnLabOrderResponse> patchVnLabOrderById(@PathVariable("pn_Id") Long pnId, @PathVariable("id") Long vnLabOrderId, @RequestBody VnLabOrderPatchRequest request) {
        return ResponseEntity.ok(vnLabOrderService.patchVnLabOrderById(pnId, vnLabOrderId, request));
    }
}
