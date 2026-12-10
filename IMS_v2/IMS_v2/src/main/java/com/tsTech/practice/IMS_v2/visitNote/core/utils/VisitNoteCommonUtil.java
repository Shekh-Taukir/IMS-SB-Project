package com.tsTech.practice.IMS_v2.visitNote.core.utils;

import lombok.extern.slf4j.Slf4j;

/// //////////////////////////////////////////
//
// Name: VisitNote Service Impl
//
// Description:
//
// Version history:
//
// v1.1 || type : Change || Dec 09, 2026 || TaukirS (ER 1030 - integrate ai tool for visitnote summary)

/// //////////////////////////////////////////

@Slf4j
public class VisitNoteCommonUtil {

    public static void logResult(String action, String methodName, Long patientId, Long pnId, Object inputData, Object resultData) {
        String logString = "VisitNote: " + action + " | " + methodName + " | patientId: " + patientId;

        if (pnId != null)
            logString += " | pnId: " + pnId;

        log.debug(logString);
        if (log.isTraceEnabled()) {

            if (inputData != null)
                logString += " | inputData: " + inputData;

            if (resultData != null)
                logString += " | resultData: " + resultData;

            log.trace(logString);
        }
    }
}
