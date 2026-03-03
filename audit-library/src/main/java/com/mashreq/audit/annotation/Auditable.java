/**
 * @author Sudhansu Srivastava
 * @since 1.0.0
 */
package com.mashreq.audit.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation to mark methods for auditing.
 * Example usage:
 * @Auditable(action = "CREATE_PAYMENT")
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Auditable {

    /**
     * Action name that will be sent to audit service
     */
    String action();
}
