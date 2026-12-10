package com.tsTech.practice.IMS_v2.visitNote.core.service;

import com.tsTech.practice.IMS_v2.visitNote.core.dto.request.AiVisitNoteInput;

public interface VisitNoteSummaryService {

    AiVisitNoteInput getAiVisitNoteSummary(Long patientId, Long pnId);
}
