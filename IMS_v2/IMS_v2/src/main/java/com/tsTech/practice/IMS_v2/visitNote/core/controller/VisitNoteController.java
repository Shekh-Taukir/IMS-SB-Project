package com.tsTech.practice.IMS_v2.visitNote.core.controller;

import com.tsTech.practice.IMS_v2.visitNote.core.dto.request.AiVisitNoteInput;
import com.tsTech.practice.IMS_v2.visitNote.core.dto.request.VisitNoteRequest;
import com.tsTech.practice.IMS_v2.visitNote.core.dto.response.AiVisitNoteSummaryResponse;
import com.tsTech.practice.IMS_v2.visitNote.core.dto.response.VisitNoteResponse;
import com.tsTech.practice.IMS_v2.visitNote.core.service.VisitNoteService;
import com.tsTech.practice.IMS_v2.visitNote.core.service.VisitNoteSummaryService;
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
// Name: VisitNote Controller
//
// Description:
//
// Version history:
//
// v1.1 || type : Change || Aug 20, 2026 || TaukirS (ER 1015 - visitnote entity coding)
// v1.2 || type : Change || Dec 03, 2026 || TaukirS (ER 1025 - swagger integration for api docs)
// v1.3 || type : Change || Dec 04, 2026 || TaukirS (ER 1026 - role based authentication setup)
// v1.4 || type : Change || Dec 09, 2026 || TaukirS (ER 1030 - integrate ai tool for visitnote summary)

/// //////////////////////////////////////////

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1")
//Dec 03, 2026 TaukirS (ER 1025 - swagger integration for api docs)
@Tag(
        name = "Visit Note Management",
        description = "Endpoints for creating, updating, and retrieving patients Visit Note"
)
public class VisitNoteController {

    private final VisitNoteService visitNoteService;
    //Dec 09, 2026 TaukirS (ER 1030 - integrate ai tool for visitnote summary)
    private final VisitNoteSummaryService visitNoteSummaryService;
    private static final String PAT_URL = "/patient/{patId}/visit";
    private static final String ID_URL = "/{id}";

    @PostMapping("/visit")
    @PreAuthorize("hasAnyRole('CLINICAL_STAFF', 'DOCTOR')")
    public ResponseEntity<VisitNoteResponse> createVisit(@Valid @RequestBody VisitNoteRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(visitNoteService.createVisit(request));
    }

    @GetMapping(PAT_URL + ID_URL)
    @PreAuthorize("hasAnyRole('FRONT_DESK', 'CLINICAL_STAFF', 'DOCTOR', 'ADMIN')")
    public ResponseEntity<VisitNoteResponse> getVisitById(@PathVariable("patId") Long patientId, @PathVariable("id") Long pnId) {
        return ResponseEntity.ok(visitNoteService.getVisitById(patientId, pnId));
    }

    @GetMapping(PAT_URL)
    @PreAuthorize("hasAnyRole('FRONT_DESK', 'CLINICAL_STAFF', 'DOCTOR', 'ADMIN')")
    public ResponseEntity<List<VisitNoteResponse>> getAllVisits(@PathVariable("patId") Long patientId) {
        return ResponseEntity.ok(visitNoteService.getAllVisits(patientId));
    }


    @PutMapping(PAT_URL + ID_URL)
    @PreAuthorize("hasAnyRole('CLINICAL_STAFF', 'DOCTOR')")
    public ResponseEntity<VisitNoteResponse> updateVisitById(@PathVariable("patId") Long patientId, @PathVariable("id") Long pnId, @Valid @RequestBody VisitNoteRequest request) {
        return ResponseEntity.ok(visitNoteService.updateVisitById(patientId, pnId, request));
    }

    @DeleteMapping(PAT_URL + ID_URL)
    @PreAuthorize("hasAnyRole('DOCTOR')")
    public ResponseEntity<Void> deleteVisitById(@PathVariable("patId") Long patientId, @PathVariable("id") Long pnId) {
        visitNoteService.deleteVisitById(patientId, pnId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping(PAT_URL + ID_URL)
    @PreAuthorize("hasAnyRole('CLINICAL_STAFF', 'DOCTOR')")
    public ResponseEntity<VisitNoteResponse> patchUpdateVisitById(@PathVariable("patId") Long patientId, @PathVariable("id") Long pnId, @RequestBody Map<String, Object> patchUpdate) {
        return ResponseEntity.ok(visitNoteService.patchUpdateVisitById(patientId, pnId, patchUpdate));
    }

    @GetMapping("/ai-summary" + PAT_URL + ID_URL)
    @PreAuthorize("hasAnyRole('FRONT_DESK', 'CLINICAL_STAFF', 'DOCTOR', 'ADMIN')")
    public ResponseEntity<AiVisitNoteSummaryResponse> getAiVisitNoteSummary(@PathVariable("patId") Long patientId, @PathVariable("id") Long pnId) {
        AiVisitNoteSummaryResponse result = visitNoteSummaryService.getAiVisitNoteSummary(patientId, pnId);
        return ResponseEntity.ok(result);
    }
}
