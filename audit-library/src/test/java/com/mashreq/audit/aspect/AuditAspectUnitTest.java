/**
 * @author Sudhansu Srivastava
 * @since 1.0.0
 */
package com.mashreq.audit.aspect;

import com.mashreq.audit.annotation.Auditable;
import com.mashreq.audit.client.AuditEventPublisher;
import com.mashreq.audit.factory.DefaultAuditEventFactory;
import com.mashreq.audit.model.AuditEvent;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuditAspectUnitTest {

    static class TestTarget {

        @Auditable(action = "TEST_ACTION")
        public String process(String value) {
            return "ok";
        }
    }

    @Test
    void auditMethod_shouldCaptureSuccessDetails() throws Throwable {
        AuditEventPublisher auditEventPublisher = mock(AuditEventPublisher.class);
        AuditAspect aspect = new AuditAspect(auditEventPublisher, new DefaultAuditEventFactory());

        ProceedingJoinPoint joinPoint = mock(ProceedingJoinPoint.class);
        Signature signature = mock(Signature.class);

        when(signature.getName()).thenReturn("process");
        when(joinPoint.getSignature()).thenReturn(signature);
        when(joinPoint.getArgs()).thenReturn(new Object[]{"arg"});
        when(joinPoint.proceed()).thenReturn("result");

        Auditable auditable = TestTarget.class
                .getMethod("process", String.class)
                .getAnnotation(Auditable.class);

        Object result = aspect.auditMethod(joinPoint, auditable);
        assertEquals("result", result);

        ArgumentCaptor<AuditEvent> captor = ArgumentCaptor.forClass(AuditEvent.class);
        verify(auditEventPublisher).publish(captor.capture());

        AuditEvent event = captor.getValue();
        assertEquals("TEST_ACTION", event.getAction());
        assertEquals("process", event.getMethodName());
        assertArrayEquals(new Object[]{"arg"}, event.getRequestParameters());
        assertEquals("result", event.getResponse());
        assertNull(event.getExceptionMessage());
    }

    @Test
    void auditMethod_shouldCaptureExceptionDetails() throws Throwable {
        AuditEventPublisher auditEventPublisher = mock(AuditEventPublisher.class);
        AuditAspect aspect = new AuditAspect(auditEventPublisher, new DefaultAuditEventFactory());

        ProceedingJoinPoint joinPoint = mock(ProceedingJoinPoint.class);
        Signature signature = mock(Signature.class);

        when(signature.getName()).thenReturn("process");
        when(joinPoint.getSignature()).thenReturn(signature);
        when(joinPoint.getArgs()).thenReturn(new Object[]{"arg"});
        when(joinPoint.proceed()).thenThrow(new IllegalStateException("boom"));

        Auditable auditable = TestTarget.class
                .getMethod("process", String.class)
                .getAnnotation(Auditable.class);

        assertThrows(IllegalStateException.class, () -> aspect.auditMethod(joinPoint, auditable));

        ArgumentCaptor<AuditEvent> captor = ArgumentCaptor.forClass(AuditEvent.class);
        verify(auditEventPublisher).publish(captor.capture());

        AuditEvent event = captor.getValue();
        assertEquals("TEST_ACTION", event.getAction());
        assertEquals("process", event.getMethodName());
        assertArrayEquals(new Object[]{"arg"}, event.getRequestParameters());
        assertNull(event.getResponse());
        assertEquals("boom", event.getExceptionMessage());
    }
}
