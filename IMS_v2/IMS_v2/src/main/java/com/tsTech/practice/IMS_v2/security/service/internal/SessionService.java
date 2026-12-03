package com.tsTech.practice.IMS_v2.security.service.internal;

import com.tsTech.practice.IMS_v2.security.entity.Session;
import com.tsTech.practice.IMS_v2.security.entity.UserMst;
import com.tsTech.practice.IMS_v2.security.repository.SessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.web.authentication.session.SessionAuthenticationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/// /////////////////////////////////////////
//
// Name: Session Service
//
// Description:
//
// Version history:
//
// v1.1 || type : Change || Dec 02, 2026 || TaukirS (ER 1024 - refresh token and sessions and security authentication)

/// //////////////////////////////////////////

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SessionService {

    private static final int SESSION_LIMIT = 2;
    private final SessionRepository sessionRepository;

    public void createNewSession(UserMst user, String refreshToken) {
        log.debug("createNewSession | creating new session for userId : {}", user.getId());

        //retrieved the list of sessions that are active for particular user and if limit is reached,
        // then needs to delete the oldest one
        List<Session> sessionList = sessionRepository.findByUser_idOrderByLastUsedAtAsc(user.getId());

        if (sessionList.size() >= SESSION_LIMIT)
            sessionRepository.deleteAllInBatch(
                    sessionList.subList(0, sessionList.size() - SESSION_LIMIT + 1)
            );

        Session newSession = Session
                .builder()
                .user(user)
                .lastUsedAt(LocalDateTime.now())
                .refreshToken(refreshToken)
                .build();

        sessionRepository.save(newSession);
    }

    public void validateRefreshToken(String refreshToken) {
        log.debug("validateRefreshToken | validating refresh token : {}", refreshToken);

        if (!sessionRepository.existsByRefreshToken(refreshToken))
            throw new SessionAuthenticationException("Session for refresh token not exists:" + refreshToken);
    }

    public void deleteSession(String refreshToken) {
        log.debug("deleteSession | deleting session for token : {}", refreshToken);
        String logMsg;

        int deletedSessions = sessionRepository.deleteByRefreshToken(refreshToken);
        logMsg = (deletedSessions == 0) ? "No sessions found " : "Session deleted ";

        log.debug("deleteSession | " + logMsg + "for refresh token : {}", refreshToken);
    }

}
