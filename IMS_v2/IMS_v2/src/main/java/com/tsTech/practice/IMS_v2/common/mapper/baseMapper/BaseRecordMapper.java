package com.tsTech.practice.IMS_v2.common.mapper.baseMapper;

import com.tsTech.practice.IMS_v2.common.dto.projectionInterface.BaseProjection;
import com.tsTech.practice.IMS_v2.common.dto.record.BaseRecord;
import com.tsTech.practice.IMS_v2.common.entity.base.BaseEntity;
import org.mapstruct.Mapper;

/// //////////////////////////////////////////
//
// Name: Base Record Mapper
//
// Description:
//
// Version history:
//
// v1.1 || type : Change || Jul 24, 2026 || TaukirS (ER 1007 - logging and dto to record changes)
// v1.2 || type : Change || Jul 30, 2026 || TaukirS (ER 1011 - flyway integration & add office and provider in patient)
// v1.3 || type : Change || Aug 17, 2026 || TaukirS (ER 1013 - case master coding)
// v1.4 || type : Change || Dec 06, 2026 || TaukirS (ER 1027 - add auditing fields and its impl)

/// /////////////////////////////////////////////

@Mapper(componentModel = "spring")
public interface BaseRecordMapper {

    default BaseRecord toBaseRecord(BaseEntity entity) {
        //Dec 06, 2026 TaukirS (ER 1027 - add auditing fields and its impl) - added createdBy and updatedBy fields
        //Aug 17, 2026 TaukirS (ER 1013 - case master coding) - moved tranId in BaseRecord at last, to find tranId easily while working on backend clients
        return new BaseRecord(
                entity.getCreatedAt(), entity.getUpdatedAt(), entity.getIsActive(),
                entity.getCreatedBy(), entity.getUpdatedBy(), entity.getTranId());
    }

    //Start Jul 30, 2026 TaukirS (ER 1011 - flyway integration & add office and provider in patient)
    default BaseRecord toBaseRecord(BaseProjection projection) {
        //Dec 06, 2026 TaukirS (ER 1027 - add auditing fields and its impl) - added createdBy and updatedBy fields
        //Aug 17, 2026 TaukirS (ER 1013 - case master coding)
        return new BaseRecord(
                projection.getCreatedAt(), projection.getUpdatedAt(), projection.getIsActive(),
                projection.getCreatedBy(), projection.getUpdatedBy(), projection.getTranId()
        );
    }
    //End Jul 30, 2026 TaukirS (ER 1011 - flyway integration & add office and provider in patient)
}
