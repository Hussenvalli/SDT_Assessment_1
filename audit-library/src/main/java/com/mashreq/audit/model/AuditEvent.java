/**
 * @author Sudhansu Srivastava
 * @since 1.0.0
 */
package com.mashreq.audit.model;

import java.time.Instant;

/**
 * Model representing an audit event
 * that will be sent to the Audit Service
 */
public class AuditEvent {

    private String action;
    private String methodName;
    private Object[] requestParameters;
    private Object response;
    private String exceptionMessage;
    private long executionTimeMs;
    private Instant startedAt;
    private Instant timestamp;

    public AuditEvent() {
        this.timestamp = Instant.now();
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getMethodName() {
        return methodName;
    }

    public void setMethodName(String methodName) {
        this.methodName = methodName;
    }

    public Object[] getRequestParameters() {
        return requestParameters;
    }

    public void setRequestParameters(Object[] requestParameters) {
        this.requestParameters = requestParameters;
    }

    public Object getResponse() {
        return response;
    }

    public void setResponse(Object response) {
        this.response = response;
    }

    public String getExceptionMessage() {
        return exceptionMessage;
    }

    public void setExceptionMessage(String exceptionMessage) {
        this.exceptionMessage = exceptionMessage;
    }

    public long getExecutionTimeMs() {
        return executionTimeMs;
    }

    public void setExecutionTimeMs(long executionTimeMs) {
        this.executionTimeMs = executionTimeMs;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(Instant startedAt) {
        this.startedAt = startedAt;
    }

    public Instant getTimestamp() {
        return timestamp;
    }
}
