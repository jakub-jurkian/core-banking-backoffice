package bank.account.dto;

import java.math.BigDecimal;

public record AccountEditDto(String ownerName,
                BigDecimal withdrawalLimit) {
}
