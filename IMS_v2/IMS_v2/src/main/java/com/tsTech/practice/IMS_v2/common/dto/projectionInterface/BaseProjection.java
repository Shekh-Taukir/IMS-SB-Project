package com.tsTech.practice.IMS_v2.common.dto.projectionInterface;

import java.time.LocalDateTime;

////////////////////////////////////////////////
//
// Name: Base Projection Interface
//
// Description:
//
// Version history:
//
// v1.1 || type : Change || Jul 30, 2026 || TaukirS (ER 1011 - flyway integration & add office and provider in patient)
// v1.1 || type : Change || Dec 06, 2026 || TaukirS (ER 1027 - add auditing fields and its impl)

////////////////////////////////////////////////

public interface BaseProjection {
    Long getTranId();
    LocalDateTime getCreatedAt();
    LocalDateTime getUpdatedAt();
    Boolean getIsActive();

    //Start Dec 06, 2026 TaukirS (ER 1027 - add auditing fields and its impl)
    Long getCreatedBy();
    Long getUpdatedBy();
    //End Dec 06, 2026 TaukirS (ER 1027 - add auditing fields and its impl)
}
