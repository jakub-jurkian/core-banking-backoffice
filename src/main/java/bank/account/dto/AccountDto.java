package bank.account.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import bank.account.Account;
import bank.account.AccountStatus;

public record AccountDto(
        Long id,
        String ownerName,
        BigDecimal balance,
        BigDecimal withdrawalLimit,
        AccountStatus status,
        LocalDateTime openedAt) {
    public static AccountDto from(Account a) {
        return new AccountDto(
                a.getId(),
                a.getOwnerName(),
                a.getBalance(),
                a.getWithdrawalLimit(),
                a.getStatus(),
                a.getOpenedAt());
    }
}
