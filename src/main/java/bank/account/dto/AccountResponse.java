package bank.account.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import bank.account.Account;
import bank.account.AccountStatus;

public record AccountResponse(
        Long id,
        String ownerName,
        BigDecimal balance,
        BigDecimal withdrawalLimit,
        AccountStatus status,
        LocalDateTime openedAt,
        Long version) {
    public static AccountResponse from(Account a) {
        return new AccountResponse(
                a.getId(),
                a.getOwnerName(),
                a.getBalance(),
                a.getWithdrawalLimit(),
                a.getStatus(),
                a.getOpenedAt(),
                a.getVersion());
    }
}
