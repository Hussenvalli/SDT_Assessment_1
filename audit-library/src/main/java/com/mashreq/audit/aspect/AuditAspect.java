/**
 * @author Sudhansu Srivastava
 * @since 1.0.0
 */
package com.mashreq.audit.aspect;

import com.mashreq.audit.annotation.Auditable;
import com.mashreq.audit.client.AuditEventPublisher;
import com.mashreq.audit.factory.AuditEventFactory;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;

import java.time.Instant;

/**
 * Aspect that intercepts methods annotated with @Auditable
 * and sends audit events automatically.
 */
@Aspect
public class AuditAspect {

    private final AuditEventPublisher auditEventPublisher;
    private final AuditEventFactory auditEventFactory;

    public AuditAspect(AuditEventPublisher auditEventPublisher, AuditEventFactory auditEventFactory) {
        this.auditEventPublisher = auditEventPublisher;
        this.auditEventFactory = auditEventFactory;
    }

    /**
     * Intercepts method execution, captures audit details,
     * and sends them to the Audit Service.
     */
    @Around("@annotation(auditable)")
    public Object auditMethod(
            ProceedingJoinPoint joinPoint,
            Auditable auditable
    ) throws Throwable {

        Instant startedAt = Instant.now();
        long startNanos = System.nanoTime();
        Object result = null;
        String exceptionMessage = null;

        try {
            // Execute the actual method
            result = joinPoint.proceed();
            return result;
        } catch (Throwable throwable) {
            exceptionMessage = throwable.getMessage();
            throw throwable;
        } finally {
            long executionTime = (System.nanoTime() - startNanos) / 1_000_000;

            var event = auditEventFactory.create(
                    auditable.action(),
                    joinPoint,
                    result,
                    exceptionMessage,
                    startedAt,
                    executionTime
            );

            // Send audit event (failure-safe)
            auditEventPublisher.publish(event);
        }
    }
}
