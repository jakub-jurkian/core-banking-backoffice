package bank.account.dto;

import java.math.BigDecimal;

public record AccountCreateDto(
        String ownerName,
        BigDecimal withdrawalLimit) {
}
