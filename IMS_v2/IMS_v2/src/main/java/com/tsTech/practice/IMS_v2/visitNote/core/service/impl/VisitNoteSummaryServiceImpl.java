package com.tsTech.practice.IMS_v2.visitNote.core.service.impl;

import com.tsTech.practice.IMS_v2.visitNote.core.dto.request.AiVisitNoteInput;
import com.tsTech.practice.IMS_v2.visitNote.core.dto.request.AiVisitNoteInput.*;
import com.tsTech.practice.IMS_v2.visitNote.core.mapper.AiVisitNoteMapper;
import com.tsTech.practice.IMS_v2.visitNote.core.mapper.VisitNoteMapper;
import com.tsTech.practice.IMS_v2.visitNote.core.repository.VisitNoteRepository;
import com.tsTech.practice.IMS_v2.visitNote.core.service.VisitNoteSummaryService;
import com.tsTech.practice.IMS_v2.visitNote.diagnosis.service.DiagnosisService;
import com.tsTech.practice.IMS_v2.visitNote.vnCareplan.dto.response.VnCareplanIcdMapResponse;
import com.tsTech.practice.IMS_v2.visitNote.vnCareplan.service.VnCareplanIcdMapService;
import com.tsTech.practice.IMS_v2.visitNote.vnCareplan.service.VnCareplanService;
import com.tsTech.practice.IMS_v2.visitNote.vnLabOrder.dto.response.VnLabOrderIcdMapResponse;
import com.tsTech.practice.IMS_v2.visitNote.vnLabOrder.dto.response.VnLabOrderResponse;
import com.tsTech.practice.IMS_v2.visitNote.vnLabOrder.service.VnLabOrderIcdMapService;
import com.tsTech.practice.IMS_v2.visitNote.vnLabOrder.service.VnLabOrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class VisitNoteSummaryServiceImpl implements VisitNoteSummaryService {

    private final VisitNoteMapper visitNoteMapper;
    private final VisitNoteRepository visitNoteRepository;

    private final DiagnosisService diagnosisService;

    private final VnCareplanService vnCareplanService;
    private final VnCareplanIcdMapService vnCareplanIcdMapService;

    private final VnLabOrderService vnLabOrderService;
    private final VnLabOrderIcdMapService vnLabOrderIcdMapService;

    private final AiVisitNoteMapper mapper;

    @Override
    public AiVisitNoteInput getAiVisitNoteSummary(Long patientId, Long pnId) {
        log.debug("Entering getAiVisitNoteSummary() | patientId: {} | pnId: {}", patientId, pnId);

        //**********************VisitNote

        //Concise format of visitnote data
        VisitNoteInput visitNoteInput = mapper.fromResponseToInput(
                //Get the VisitNote Data for pnId
                visitNoteMapper.fromProjectionToResponse(
                        visitNoteRepository.getVisitNoteProjById(patientId, pnId)
                )
        );

        //**********************Diagnosis
        //Get the Diagnosis data for pnId
        DiagnosisInput diagnosisInput = mapper.fromResponseToInput(
                diagnosisService.getDiagnosisByPnId(patientId, pnId)
        );

        //**********************Vn Careplan Data
        //Get the VnCareplan List per pnId, and its corresponding list of Icds based on VnCareplan
        List<VnCareplanWithIcdResponse.VnCareplanInput> vnCareplanInputs = mapper.fromVnCareplanResponseListToInputList(
                vnCareplanService.getVnCareplanList(pnId)
        );

        //get the list of icd list added in vnCareplan entity for pnId
        List<VnCareplanIcdMapResponse> vnCareplanIcdMapListPerVn = vnCareplanIcdMapService.getVnCareplanIcdMapListPerVisit(pnId);

        //Maps vnCareplanId -> List of icds added in vnCareplans added in visit note
        Map<Long, List<VnCareplanIcdMapResponse>> vnCareplanIcdsToVnCareplanMap = vnCareplanIcdMapListPerVn
                .stream()
                .collect(Collectors.groupingBy(x -> x.vnCareplanId()));

        //Maps vnCareplanId -> vnCareplan data added against pnId
        Map<Long, VnCareplanWithIcdResponse.VnCareplanInput> vnCareplanIdToResponseMap = vnCareplanInputs
                .stream()
                .collect(Collectors.toMap(
                        x -> x.tranId(),
                        Function.identity()
                ));

        //generate the final list for record: VnCareplanData +
        List<VnCareplanWithIcdResponse> careplanResult = new ArrayList<>();
        vnCareplanIdToResponseMap.forEach((id, careplanData) -> {
            careplanResult.add(
                    new VnCareplanWithIcdResponse(
                            careplanData, vnCareplanIcdsToVnCareplanMap.get(id)
                    )
            );
        });

        //**********************Vn LabOrder data
        //Get the VnLabOrder list per pnId, and its corresponding list of Laborders that are added in this visit
//        List<VnLabOrderResponse> vnLabOrderResponses = vnLabOrderService.getVnLabOrderList(pnId);

        List<VnLabOrderWithIcdResponse.VnLabOrderInput> vnLabOrderInputs = mapper.fromVnLabOrderResponseListToInputList(
                vnLabOrderService.getVnLabOrderList(pnId)
        );

        List<VnLabOrderIcdMapResponse> vnLabOrderIcdMapResponses = vnLabOrderIcdMapService.getVnLabOrderIcdMapListPerVisit(pnId);

        //maps : vnLabOrderId ->  List of VnLabOrderIcdMapResonse
        Map<Long, List<VnLabOrderIcdMapResponse>> vnLabOrderIdToIcdListMap = vnLabOrderIcdMapResponses
                .stream()
                .collect(Collectors.groupingBy(VnLabOrderIcdMapResponse::vnLabOrderId));

        Map<Long, VnLabOrderWithIcdResponse.VnLabOrderInput> vnLabOrderIdToResponseMap = vnLabOrderInputs
                .stream()
                .collect(Collectors.toMap(
                        x -> x.tranId(),
                        Function.identity()
                ));


        //collecting into a record that holds labOrderResponse -> List of LabOrderIcdMapResponse
        List<VnLabOrderWithIcdResponse> vnLabOrderResult = new ArrayList<>();

        vnLabOrderIdToResponseMap.forEach((id, vnLabOrderData) -> {
            vnLabOrderResult.add(
                    new VnLabOrderWithIcdResponse(
                            vnLabOrderData, vnLabOrderIdToIcdListMap.get(id)
                    ));
        });

        /*return new VisitNoteClinicalBundle(
                vnResponse,
                diagnosisResponseByPnId,
                careplanResult,
                vnLabOrderWithIcdResponses
        );*/

        return new AiVisitNoteInput(
                visitNoteInput,
                diagnosisInput,
                careplanResult,
                vnLabOrderResult
        );
    }
}
