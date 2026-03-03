/**
 * @author Sudhansu Srivastava
 * @since 1.0.0
 */
package com.mashreq.sample.controller;

import com.mashreq.audit.model.AuditEvent;
import com.mashreq.sample.audit.AuditEventStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/audit")
public class MockAuditController {

    private static final Logger log = LoggerFactory.getLogger(MockAuditController.class);

    private final AuditEventStore auditEventStore;

    public MockAuditController(AuditEventStore auditEventStore) {
        this.auditEventStore = auditEventStore;
    }

    @PostMapping
    public void audit(@RequestBody AuditEvent event) {

        auditEventStore.setLastEvent(event);
        log.info("AUDIT RECEIVED: {}", event.getAction());
    }
}
