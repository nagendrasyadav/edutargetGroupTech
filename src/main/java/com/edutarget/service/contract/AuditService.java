package com.edutarget.service.contract;

public interface AuditService {
    void logCreate(Long actorId, String actorCode, String entity, Long entityId, String entityCode, Object before, Object after);

    void logUpdate(Long actorId, String actorCode, String entity, Long entityId, String entityCode, Object before, Object after);
    void logDelete(Long actorId, String actorCode, String entity, Long entityId, String entityCode, Object before, Object after);

    void logAction(Long actorId, String actorCode, String action, String entity, Long entityId, String entityCode, Object before, Object after);
}
