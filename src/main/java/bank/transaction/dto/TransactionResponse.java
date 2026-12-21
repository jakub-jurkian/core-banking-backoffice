package bank.transaction.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import bank.transaction.Transaction;
import bank.transaction.TransactionType;

public record TransactionResponse(
                Long transactionId,
                Long accountId,
                String ownerName,
                String title,
                BigDecimal amount,
                LocalDateTime createdAt,
                TransactionType type) {

        public static TransactionResponse from(Transaction t) {
                return new TransactionResponse(
                                t.getId(),
                                t.getAccount().getId(),
                                t.getAccount().getOwnerName(),
                                t.getTitle(),
                                t.getAmount(),
                                t.getCreatedAt(),
                                t.getType());
        }
}
