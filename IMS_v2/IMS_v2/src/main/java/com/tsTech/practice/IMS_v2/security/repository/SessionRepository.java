package com.tsTech.practice.IMS_v2.security.repository;

import com.tsTech.practice.IMS_v2.security.entity.Session;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/// /////////////////////////////////////////
//
// Name: Session Repository
//
// Description:
//
// Version history:
//
// v1.1 || type : Change || Dec 02, 2026 || TaukirS (ER 1024 - refresh token and sessions and security authentication)

/// //////////////////////////////////////////

@Repository
public interface SessionRepository extends JpaRepository<Session, Long> {

    List<Session> findByUser_idOrderByLastUsedAtAsc(Long userId);

    boolean existsByRefreshToken(String refreshToken);

    int deleteByRefreshToken(String refreshToken);

}