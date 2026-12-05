package com.tsTech.practice.IMS_v2.common.audit;

import com.tsTech.practice.IMS_v2.security.entity.UserMst;
import org.springframework.data.domain.AuditorAware;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;

/// /////////////////////////////////////////////
//
// Name: Auditor Aware Impl
//
// Description: Broadcasts the created/updated by fields for auditing in eacch entity
//
// Version history:
//
// v1.1 || type : Change || Dec 06, 2026 || TaukirS (ER 1027 - add auditing fields and its impl)

/// /////////////////////////////////////////////

@Component(value = "auditorProvider")
public class AuditorAwareImpl implements AuditorAware<Long> {

    private static final long SYSTEM_USER_ID = -1L;

    @Override
    public Optional<Long> getCurrentAuditor() {
        UserMst user = (UserMst) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (user != null)
            return Optional.of(user.getId());
        else
            return Optional.of(SYSTEM_USER_ID);
    }
}
