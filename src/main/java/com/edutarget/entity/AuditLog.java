package com.edutarget.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "audit_log")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "actor_user_id")
    private Long actorUserId;
    @Column(name = "actor_user_code", length = 100)
    private String actorUserCode;
    @Column(length = 100)
    private String action;
    @Column(name = "entity_name", length = 100)
    private String entityName;
    @Column(name = "entity_id")
    private Long entityId;
    @Column(name = "entity_code", length = 100)
    private String entityCode;
    @Column(name = "payload_before", columnDefinition = "JSON")
    private String payloadBefore;
    @Column(name = "payload_after", columnDefinition = "JSON")
    private String payloadAfter;
    @Column(name = "ip_address", length = 100)
    private String ipAddress;
    @Builder.Default
    @Column(name = "created_at")
    private Instant createdAt = Instant.now();
}
