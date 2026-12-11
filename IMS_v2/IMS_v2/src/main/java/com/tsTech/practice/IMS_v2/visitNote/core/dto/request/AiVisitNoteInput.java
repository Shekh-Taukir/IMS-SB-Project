package com.tsTech.practice.IMS_v2.visitNote.core.dto.request;

import com.tsTech.practice.IMS_v2.visitNote.diagnosis.dto.response.DiagnosisIcdMapResponse;
import com.tsTech.practice.IMS_v2.visitNote.vnCareplan.dto.response.VnCareplanIcdMapResponse;
import com.tsTech.practice.IMS_v2.visitNote.vnLabOrder.dto.response.VnLabOrderIcdMapResponse;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record AiVisitNoteInput(
        VisitNoteInput visitNoteInput,
        DiagnosisInput diagnosisInput,
        List<VnCareplanWithIcdResponse> careplanResponse,
        List<VnLabOrderWithIcdResponse> vnLabOrderResponse
) {
    public record VisitNoteInput(
            String description,
            Boolean isBillable,

//            Long patientId,
            String patientName,

//            Long officeId,
            String officeName,

//            Long providerId,
            String providerName,

//            Long visitTypeId,
            String visitTypeName,

            LocalDate encounterDate,
            String procedure,
            String note
    ) {
    }

    public record DiagnosisInput(
//            Long pnId,
            String vnDescription,
//            Long patientId,
            String patientName,
            LocalDate takenAt,
            String note,
            List<DiagnosisIcdMapResponse> icdItemList
    ) {
    }

    public record VnCareplanWithIcdResponse(
            VnCareplanInput vnCareplanInput,
            List<VnCareplanIcdMapResponse> vnCareplanIcdMapInputList
    ) {
        public record VnCareplanInput(
                String description,
                Long seq,
//                Long careplanId,
//                Long pnId,
                Long tranId
        ) {

        }
    }

    public record VnLabOrderWithIcdResponse(
            VnLabOrderInput vnLabOrderInput,
            List<VnLabOrderIcdMapResponse> vnLabOrderIcdMapResponseList
    ) {
        public record VnLabOrderInput(
//                Long pnId,
//                Long labOrderId,
                LocalDateTime takenAt,
                String note,
                Long tranId
        ) {
        }
    }
}
