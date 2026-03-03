/**
 * @author Sudhansu Srivastava
 * @since 1.0.0
 */
package com.mashreq.audit.client;

import com.mashreq.audit.model.AuditEvent;

/**
 * Abstraction for publishing audit events.
 */
public interface AuditEventPublisher {

    void publish(AuditEvent event);
}
