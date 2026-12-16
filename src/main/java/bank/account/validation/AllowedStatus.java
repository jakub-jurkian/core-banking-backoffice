package bank.account.validation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import bank.account.AccountStatus;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = AllowedStatusValidator.class)
public @interface AllowedStatus {
    AccountStatus[] value();

    String message() default "status is not allowed here";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}