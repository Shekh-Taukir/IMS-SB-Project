package com.tsTech.practice.IMS_v2.security.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDateTime;

/// /////////////////////////////////////////
//
// Name: Session Entity
//
// Description:
//
// Version history:
//
// v1.1 || type : Change || Dec 02, 2026 || TaukirS (ER 1024 - refresh token and sessions and security authentication)

/// //////////////////////////////////////////

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(
        name = "session_mst",
        indexes = @Index(name = "idx_session_mst_refresh_token", columnList = "refreshToken")
)
public class Session {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", updatable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private UserMst user;

    @Column(nullable = false)
    private String refreshToken;

    @Column(nullable = false)
    private LocalDateTime lastUsedAt;
}
