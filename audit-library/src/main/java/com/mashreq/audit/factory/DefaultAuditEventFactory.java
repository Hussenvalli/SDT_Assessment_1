/**
 * @author Sudhansu Srivastava
 * @since 1.0.0
 */
package com.mashreq.audit.factory;

import com.mashreq.audit.model.AuditEvent;
import org.aspectj.lang.ProceedingJoinPoint;

import java.time.Instant;

/**
 * Default implementation for audit event construction.
 */
public class DefaultAuditEventFactory implements AuditEventFactory {

    @Override
    public AuditEvent create(
            String action,
            ProceedingJoinPoint joinPoint,
            Object response,
            String exceptionMessage,
            Instant startedAt,
            long executionTimeMs
    ) {
        AuditEvent event = new AuditEvent();
        event.setAction(action);
        event.setMethodName(joinPoint.getSignature().getName());
        event.setRequestParameters(joinPoint.getArgs());
        event.setResponse(response);
        event.setExceptionMessage(exceptionMessage);
        event.setExecutionTimeMs(executionTimeMs);
        event.setStartedAt(startedAt);
        return event;
    }
}
