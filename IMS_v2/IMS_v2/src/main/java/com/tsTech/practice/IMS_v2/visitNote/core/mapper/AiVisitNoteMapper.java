package com.tsTech.practice.IMS_v2.visitNote.core.mapper;

import com.tsTech.practice.IMS_v2.visitNote.core.dto.request.AiVisitNoteInput.*;
import com.tsTech.practice.IMS_v2.visitNote.core.dto.response.VisitNoteResponse;
import com.tsTech.practice.IMS_v2.visitNote.diagnosis.dto.response.DiagnosisResponse;
import com.tsTech.practice.IMS_v2.visitNote.vnCareplan.dto.response.VnCareplanResponse;
import com.tsTech.practice.IMS_v2.visitNote.vnLabOrder.dto.response.VnLabOrderResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface AiVisitNoteMapper {

    VisitNoteInput fromResponseToInput(VisitNoteResponse visitNoteResponse);

    DiagnosisInput fromResponseToInput(DiagnosisResponse diagnosisResponse);

    @Mapping(target = "tranId", source = "baseRecord.tranId")
    VnCareplanWithIcdResponse.VnCareplanInput fromResponseToInput(VnCareplanResponse vnCareplanResponse);

    @Mapping(target = "tranId", source = "baseRecord.tranId")
    VnLabOrderWithIcdResponse.VnLabOrderInput fromResponseToInput(VnLabOrderResponse vnLabOrderResponse);

    List<VnCareplanWithIcdResponse.VnCareplanInput> fromVnCareplanResponseListToInputList(List<VnCareplanResponse> vnCareplanResponse);

    List<VnLabOrderWithIcdResponse.VnLabOrderInput> fromVnLabOrderResponseListToInputList(List<VnLabOrderResponse> vnLabOrderResponse);

}
