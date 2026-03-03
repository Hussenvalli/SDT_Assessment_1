/**
 * @author Sudhansu Srivastava
 * @since 1.0.0
 */
package com.mashreq.audit.factory;

import com.mashreq.audit.model.AuditEvent;
import org.aspectj.lang.ProceedingJoinPoint;

import java.time.Instant;

/**
 * Abstraction for constructing audit payloads.
 */
public interface AuditEventFactory {

    AuditEvent create(
            String action,
            ProceedingJoinPoint joinPoint,
            Object response,
            String exceptionMessage,
            Instant startedAt,
            long executionTimeMs
    );
}
