package bank.account.dto;

import java.math.BigDecimal;

import bank.account.AccountStatus;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AccountUpdateRequest(@NotBlank(message = "owner name is required")
        @Size(min = 2, max = 30, message = "owner name must be between 2 and 30 characters")
        String ownerName,
        @NotNull(message = "withdrawal limit is required")
        @DecimalMin(value = "0.00", message = "withdrawal limit cannot be negative")
        @DecimalMax(value = "20000.00", message = "withdrawal limit cannot exceed 20000")
        @Digits(integer = 5, fraction = 2, message = "withdrawal limit can have at most 2 decimal places")
        BigDecimal withdrawalLimit,
        @NotNull(message = "status is required")
        AccountStatus status,
        @NotNull(message = "version is required")
        Long version
) {
}
