package bank.account.validation;

import java.util.Set;

import bank.account.AccountStatus;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class AllowedStatusValidator implements ConstraintValidator<AllowedStatus, AccountStatus> {
    private Set<AccountStatus> allowed;

    @Override
    public void initialize(AllowedStatus annotation) {
        allowed = Set.of(annotation.value());
    }

    @Override
    public boolean isValid(AccountStatus value, ConstraintValidatorContext context) {
        return value == null || allowed.contains(value);
    }
}
