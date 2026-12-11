package com.tsTech.practice.IMS_v2.visitNote.core.dto.response;

/// //////////////////////////////////////////
//
// Name: Ai VisitNote Summary Response
//
// Description:
//
// Version history:
//
// v1.1 || type : Change || Dec 10, 2026 || TaukirS (ER 1030 - integrate ai tool for visitnote summary)

/// /////////////////////////////////////////////

public record AiVisitNoteSummaryResponse(
        Long pnId,
        String clinicalSummaryNote,
        boolean aiGenerated
) {
}
