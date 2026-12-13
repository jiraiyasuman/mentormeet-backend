package com.__on_1_mentor_meet_labmetrix_internships_backend.aspect;
import java.lang.annotation.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.AuditAction;
@Target(ElementType.METHOD) @Retention(RetentionPolicy.RUNTIME) @Documented
public @interface Auditable {
    AuditAction action();
    String entityName();
    int entityIdArgument() default -1;
}