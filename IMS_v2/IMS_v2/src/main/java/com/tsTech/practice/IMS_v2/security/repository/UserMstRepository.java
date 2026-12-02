package com.tsTech.practice.IMS_v2.security.repository;

import com.tsTech.practice.IMS_v2.security.entity.UserMst;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/// //////////////////////////////////////////
//
// Name: User Repository
//
// Description:
//
// Version history:
//
// v1.1 || type : Change || Dec 01, 2026 || TaukirS (ER 1023 - spring security setup coding)

/// /////////////////////////////////////////////

public interface UserMstRepository extends JpaRepository<UserMst, Long> {

    Optional<UserMst> findByEmail(String email);

    boolean existsByEmail(String email);
}