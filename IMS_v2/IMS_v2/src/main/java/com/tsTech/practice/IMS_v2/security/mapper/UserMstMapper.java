package com.tsTech.practice.IMS_v2.security.mapper;

import com.tsTech.practice.IMS_v2.security.dto.response.UserMstResponse;
import com.tsTech.practice.IMS_v2.security.entity.UserMst;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

/// /////////////////////////////////////////////
//
// Name: User Mst Mapper
//
// Description:
//
// Version history:
//
// v1.1 || type : Change || Dec 04, 2026 || TaukirS (ER 1026 - role based authentication setup)

/// /////////////////////////////////////////////

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface UserMstMapper {

    UserMstResponse toResponse(UserMst userMst);

    List<UserMstResponse> toResponseList(List<UserMst> userMstList);
}
