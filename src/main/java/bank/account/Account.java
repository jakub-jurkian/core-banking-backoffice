package bank.account;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import bank.account.exception.AccountClosedException;
import bank.account.exception.InsufficientFundsException;
import bank.account.exception.WithdrawalLimitExceededException;
import bank.transaction.Transaction;

import jakarta.persistence.Version;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;

@Entity
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 30)
    private String ownerName;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balance;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal withdrawalLimit;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private AccountStatus status;

    @Column(nullable = false)
    private LocalDateTime openedAt;

    @Version
    private Long version;

    @OneToMany(mappedBy = "account")
    private List<Transaction> transactions = new ArrayList<>();

    protected Account() {
    }

    public Account(String ownerName, BigDecimal withdrawalLimit, AccountStatus status) {
        this.ownerName = ownerName;
        this.withdrawalLimit = withdrawalLimit;
        this.status = status;
        this.balance = BigDecimal.ZERO;
        this.openedAt = LocalDateTime.now();
    }

    public void deposit(BigDecimal amount) {
        if (this.status == AccountStatus.CLOSED) {
            throw new AccountClosedException("The account is already closed.");
        }
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("Deposit amount must be positive.");
        }
        this.balance = this.balance.add(amount);
    }

    public void withdraw(BigDecimal amount) {
        if (this.status == AccountStatus.CLOSED) {
            throw new AccountClosedException("The account is already closed.");
        }
        if (amount.compareTo(withdrawalLimit) > 0) {
            throw new WithdrawalLimitExceededException("This operation exceeds withdrawal limit.");
        }
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be positive.");
        }
        if (this.balance.compareTo(amount) < 0) {
            throw new InsufficientFundsException("You have insufficient funds for this operation.");
        }
        this.balance = this.balance.subtract(amount);
    }

    public void update(String ownerName, BigDecimal withdrawalLimit, AccountStatus status) {
        if (this.status == AccountStatus.CLOSED) {
            throw new AccountClosedException("The account is already closed.");
        }

        this.ownerName = ownerName;
        this.withdrawalLimit = withdrawalLimit;
        this.status = status;
    }

    public void freeze() {
        this.status = AccountStatus.FROZEN;
    }

    public void close() {
        this.status = AccountStatus.CLOSED;
    }

    public Long getId() {
        return this.id;
    }

    public String getOwnerName() {
        return this.ownerName;
    }

    public BigDecimal getBalance() {
        return this.balance;
    }

    public BigDecimal getWithdrawalLimit() {
        return this.withdrawalLimit;
    }

    public AccountStatus getStatus() {
        return this.status;
    }

    public LocalDateTime getOpenedAt() {
        return this.openedAt;
    }

    public Long getVersion() {
        return this.version;
    }
}