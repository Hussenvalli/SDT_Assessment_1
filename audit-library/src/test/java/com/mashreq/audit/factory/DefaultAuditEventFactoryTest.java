/**
 * @author Sudhansu Srivastava
 * @since 1.0.0
 */
package com.mashreq.audit.factory;

import com.mashreq.audit.model.AuditEvent;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DefaultAuditEventFactoryTest {

    @Test
    void create_shouldBuildExpectedAuditEvent() {
        DefaultAuditEventFactory factory = new DefaultAuditEventFactory();
        ProceedingJoinPoint joinPoint = mock(ProceedingJoinPoint.class);
        Signature signature = mock(Signature.class);
        Instant startedAt = Instant.now();

        when(joinPoint.getSignature()).thenReturn(signature);
        when(signature.getName()).thenReturn("process");
        when(joinPoint.getArgs()).thenReturn(new Object[]{"arg1", 42});

        AuditEvent event = factory.create(
                "TEST_ACTION",
                joinPoint,
                "ok",
                null,
                startedAt,
                12L
        );

        assertEquals("TEST_ACTION", event.getAction());
        assertEquals("process", event.getMethodName());
        assertArrayEquals(new Object[]{"arg1", 42}, event.getRequestParameters());
        assertEquals("ok", event.getResponse());
        assertEquals(startedAt, event.getStartedAt());
        assertEquals(12L, event.getExecutionTimeMs());
    }
}
