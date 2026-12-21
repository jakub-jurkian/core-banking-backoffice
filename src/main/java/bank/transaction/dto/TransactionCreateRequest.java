package bank.transaction.dto;

import java.math.BigDecimal;

import bank.transaction.TransactionType;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record TransactionCreateRequest(
                @NotBlank
                @Size(max = 30)
                String title,
                @NotNull
                @Positive
                @Digits(fraction = 2, integer = 5)
                BigDecimal amount,
                @NotNull
                TransactionType type) {
}
