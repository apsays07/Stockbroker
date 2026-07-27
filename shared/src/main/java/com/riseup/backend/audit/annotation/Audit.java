package com.riseup.backend.audit.annotation;

import com.riseup.backend.audit.domain.AuditActionType;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Audit {
    AuditActionType action();
    String entity() default "";
    String description() default "";
}
