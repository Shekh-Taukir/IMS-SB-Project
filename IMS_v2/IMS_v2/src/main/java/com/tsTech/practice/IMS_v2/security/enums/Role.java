package com.tsTech.practice.IMS_v2.security.enums;

/// //////////////////////////////////////////
//
// Name: Role Enum
//
// Description:
//
// Version history:
//
// v1.1 || type : Change || Dec 04, 2026 || TaukirS (ER 1026 - role based authentication setup)

/// /////////////////////////////////////////////

public enum Role {
    FRONT_DESK,      // Registers patients, manages cases & insurance, books appointments
    CLINICAL_STAFF,  // Medical Assistants (MA) / Nurses: pre-visit vitals, intake notes, prepping lab orders
    DOCTOR,          // Full clinical access: signs visit notes, adds diagnoses, finalizes careplans & lab orders
    ADMIN            // System setup: manages offices, providers, visit types, ICD codes, templates
}
