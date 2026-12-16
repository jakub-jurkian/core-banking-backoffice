package bank.seed;

import java.math.BigDecimal;
import java.util.List;
import java.util.Random;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import bank.account.Account;
import bank.account.AccountStatus;
import bank.account.repository.AccountRepository;
import bank.transaction.Transaction;
import bank.transaction.TransactionType;
import bank.transaction.repository.TransactionRepository;

/**
 * Fills an empty database with synthetic accounts and transactions.
 * Runs on every start, but does nothing when accounts already exist.
 */
@Component
public class DataSeeder implements ApplicationRunner {

    private static final BigDecimal MIN_DEPOSIT = new BigDecimal("100.00");
    private static final BigDecimal MAX_DEPOSIT = new BigDecimal("5000.00");
    private static final BigDecimal MIN_WITHDRAWAL = new BigDecimal("50.00");

    private static final List<String> DEPOSIT_TITLES = List.of(
            "Wpłata gotówkowa", "Wynagrodzenie", "Przelew przychodzący", "Zwrot podatku");
    private static final List<String> WITHDRAWAL_TITLES = List.of(
            "Wypłata w oddziale", "Opłata za czynsz", "Przelew wychodzący", "Rachunek za prąd");
    private static final String CLOSING_TITLE = "Wypłata środków przy zamknięciu rachunku";

    // owner, withdrawal limit, final status, number of regular transactions
    private static final List<AccountSeed> ACCOUNTS = List.of(
            new AccountSeed("Jan Kowalski", "5000.00", AccountStatus.ACTIVE, 6),
            new AccountSeed("Anna Nowak", "3000.00", AccountStatus.ACTIVE, 8),
            new AccountSeed("Piotr Wiśniewski", "10000.00", AccountStatus.ACTIVE, 5),
            new AccountSeed("Katarzyna Wójcik", "2000.00", AccountStatus.ACTIVE, 7),
            new AccountSeed("Tomasz Kamiński", "1500.00", AccountStatus.ACTIVE, 3),
            new AccountSeed("Magdalena Lewandowska", "8000.00", AccountStatus.ACTIVE, 6),
            new AccountSeed("Michał Zieliński", "4000.00", AccountStatus.ACTIVE, 4),
            new AccountSeed("Agnieszka Szymańska", "2500.00", AccountStatus.ACTIVE, 8),
            new AccountSeed("Krzysztof Woźniak", "6000.00", AccountStatus.ACTIVE, 2),
            new AccountSeed("Ewa Dąbrowska", "1000.00", AccountStatus.ACTIVE, 5),
            new AccountSeed("Paweł Kozłowski", "7000.00", AccountStatus.ACTIVE, 7),
            new AccountSeed("Joanna Jankowska", "3500.00", AccountStatus.ACTIVE, 4),
            new AccountSeed("Marcin Mazur", "5000.00", AccountStatus.ACTIVE, 6),
            new AccountSeed("Monika Kwiatkowska", "2000.00", AccountStatus.ACTIVE, 3),
            new AccountSeed("Kowalski, Jan", "4500.00", AccountStatus.ACTIVE, 5),
            new AccountSeed("\"Alfa\" Sp. z o.o.", "20000.00", AccountStatus.ACTIVE, 8),
            new AccountSeed("Firma \"Beta\", s.c.", "15000.00", AccountStatus.ACTIVE, 6),
            new AccountSeed("Zofia Krawczyk", "1200.00", AccountStatus.ACTIVE, 0),
            new AccountSeed("Adam Piotrowski", "3000.00", AccountStatus.ACTIVE, 0),
            new AccountSeed("Natalia Grabowska", "2500.00", AccountStatus.ACTIVE, 0),
            new AccountSeed("Łukasz Nowakowski", "5000.00", AccountStatus.FROZEN, 5),
            new AccountSeed("Karolina Pawłowska", "2000.00", AccountStatus.FROZEN, 4),
            new AccountSeed("Grzegorz Michalski", "9000.00", AccountStatus.FROZEN, 6),
            new AccountSeed("Aleksandra Nowicka", "1500.00", AccountStatus.FROZEN, 3),
            new AccountSeed("Dariusz Adamczyk", "3000.00", AccountStatus.FROZEN, 2),
            new AccountSeed("Beata Dudek", "4000.00", AccountStatus.FROZEN, 0),
            new AccountSeed("Rafał Zając", "2500.00", AccountStatus.CLOSED, 4),
            new AccountSeed("Justyna Wieczorek", "6000.00", AccountStatus.CLOSED, 5),
            new AccountSeed("Sebastian Jabłoński", "1000.00", AccountStatus.CLOSED, 3),
            new AccountSeed("Iwona Król", "3000.00", AccountStatus.CLOSED, 0));

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final Random random = new Random(42); // fixed seed: the same data after every reset

    public DataSeeder(AccountRepository accountRepository, TransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (accountRepository.count() > 0) {
            return;
        }
        for (AccountSeed seed : ACCOUNTS) {
            seedAccount(seed);
        }
    }

    private void seedAccount(AccountSeed seed) {
        BigDecimal limit = new BigDecimal(seed.withdrawalLimit());
        Account account = accountRepository.save(new Account(seed.ownerName(), limit, AccountStatus.ACTIVE));

        // the seeder tracks the balance itself to choose withdrawals that the rules allow
        BigDecimal balance = BigDecimal.ZERO;
        for (int i = 0; i < seed.transactionCount(); i++) {
            boolean canWithdraw = balance.compareTo(MIN_WITHDRAWAL) >= 0;
            if (canWithdraw && random.nextBoolean()) {
                BigDecimal max = balance.min(limit); // never above the balance or the limit
                BigDecimal amount = randomAmount(MIN_WITHDRAWAL, max);
                withdraw(account, amount, pick(WITHDRAWAL_TITLES));
                balance = balance.subtract(amount);
            } else {
                BigDecimal amount = randomAmount(MIN_DEPOSIT, MAX_DEPOSIT);
                deposit(account, amount, pick(DEPOSIT_TITLES));
                balance = balance.add(amount);
            }
        }

        if (seed.status() == AccountStatus.CLOSED) {
            // closing is allowed only at zero balance, so pay everything out first
            while (balance.signum() > 0) {
                BigDecimal payout = balance.min(limit);
                withdraw(account, payout, CLOSING_TITLE);
                balance = balance.subtract(payout);
            }
            account.close();
        } else if (seed.status() == AccountStatus.FROZEN) {
            account.freeze();
        }
    }

    private void deposit(Account account, BigDecimal amount, String title) {
        account.deposit(amount);
        transactionRepository.save(new Transaction(account, TransactionType.DEPOSIT, amount, title));
    }

    private void withdraw(Account account, BigDecimal amount, String title) {
        account.withdraw(amount);
        transactionRepository.save(new Transaction(account, TransactionType.WITHDRAWAL, amount, title));
    }

    /** Random amount between min and max (inclusive), with exactly two decimal places. */
    private BigDecimal randomAmount(BigDecimal min, BigDecimal max) {
        long minCents = min.movePointRight(2).longValueExact();
        long maxCents = max.movePointRight(2).longValueExact();
        return BigDecimal.valueOf(random.nextLong(minCents, maxCents + 1), 2);
    }

    private String pick(List<String> titles) {
        return titles.get(random.nextInt(titles.size()));
    }

    private record AccountSeed(String ownerName, String withdrawalLimit, AccountStatus status, int transactionCount) {
    }
}
