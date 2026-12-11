package com.tsTech.practice.IMS_v2.visitNote.core.service;

import com.tsTech.practice.IMS_v2.visitNote.core.dto.response.AiVisitNoteSummaryResponse;

public interface VisitNoteSummaryService {

    AiVisitNoteSummaryResponse getAiVisitNoteSummary(Long patientId, Long pnId);
}
