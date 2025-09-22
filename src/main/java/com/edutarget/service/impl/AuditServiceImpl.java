package com.edutarget.service.impl;

import com.edutarget.entity.AuditLog;
import com.edutarget.repository.AuditLogRepository;
import com.edutarget.service.contract.AuditService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.slf4j.*;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class AuditServiceImpl implements AuditService {
    private static final Logger log = LoggerFactory.getLogger(AuditServiceImpl.class);

    private final AuditLogRepository auditLogRepository;
    private final ObjectMapper objectMapper;

    @Override
    public void logCreate(Long actorId, String actorCode, String entity, Long entityId, String entityCode, Object before, Object after) {
        logAction(actorId, actorCode, "CREATE", entity, entityId, entityCode, before, after);
    }

    @Override
    public void logUpdate(Long actorId, String actorCode, String entity, Long entityId, String entityCode, Object before, Object after) {
        logAction(actorId, actorCode, "UPDATE", entity, entityId, entityCode, before, after);
    }

    @Override
    public void logDelete(Long actorId, String actorCode, String entity, Long entityId, String entityCode, Object before, Object after) {
        logAction(actorId, actorCode, "DELETE", entity, entityId, entityCode, before, after);
    }

    @Override
    public void logAction(Long actorId, String actorCode, String action, String entity, Long entityId, String entityCode, Object before, Object after) {
        try {
            String beforeJson = (before == null) ? null : objectMapper.writeValueAsString(before);
            String afterJson = (after == null) ? null : objectMapper.writeValueAsString(after);

            AuditLog a = AuditLog.builder()
                    .actorUserId(actorId)
                    .actorUserCode(actorCode)
                    .action(action)
                    .entityName(entity)
                    .entityId(entityId)
                    .entityCode(entityCode)
                    .payloadBefore(beforeJson)
                    .payloadAfter(afterJson)
                    .ipAddress(null)
                    .createdAt(Instant.now())
                    .build();
            auditLogRepository.save(a);
        } catch (Exception ex) {
            // Audit failure should not block main flow. Log as error.
            log.error("Failed to write audit log: {}", ex.getMessage(), ex);
        }
    }
}
