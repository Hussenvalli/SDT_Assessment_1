/**
 * @author Sudhansu Srivastava
 * @since 1.0.0
 */
package com.mashreq.sample.audit;

import com.mashreq.audit.model.AuditEvent;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicReference;

@Component
public class AuditEventStore {

    private final AtomicReference<AuditEvent> lastEvent = new AtomicReference<>();
    private final CopyOnWriteArrayList<AuditEvent> events = new CopyOnWriteArrayList<>();

    public void setLastEvent(AuditEvent event) {
        lastEvent.set(event);
        events.add(event);
    }

    public AuditEvent getLastEvent() {
        return lastEvent.get();
    }

    public List<AuditEvent> getEvents() {
        return new ArrayList<>(events);
    }

    public void clear() {
        lastEvent.set(null);
        events.clear();
    }
}
