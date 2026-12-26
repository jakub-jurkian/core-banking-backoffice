package bank.account.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import bank.account.Account;
import bank.account.AccountStatus;
import bank.account.dto.AccountCreateRequest;
import bank.account.dto.AccountResponse;
import bank.account.dto.AccountUpdateRequest;
import bank.account.repository.AccountRepository;
import bank.common.NotFoundException;
import bank.transaction.repository.TransactionRepository;

@Service
public class AccountService {
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final AccountCsvExporter accountCsvExporter;

    public AccountService(AccountRepository accountRepository, TransactionRepository transactionRepository,
            AccountCsvExporter accountCsvExporter) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.accountCsvExporter = accountCsvExporter;
    }

    @Transactional(readOnly = true)
    public Page<AccountResponse> getAllAccounts(AccountStatus status,
            Pageable pageable) {
        if (status == null) {
            return accountRepository.findAll(pageable)
                    .map(AccountResponse::from);
        } else {
            return accountRepository.findByStatus(status, pageable)
                    .map(AccountResponse::from);
        }
    }

    @Transactional(readOnly = true)
    public AccountResponse getAccount(Long id) {
        return accountRepository.findById(id)
                .map(AccountResponse::from)
                .orElseThrow(() -> new NotFoundException("Account with id " + id + " not found"));
    }

    @Transactional
    public Long addAccount(AccountCreateRequest request) {
        Account account = new Account(request.ownerName(), request.withdrawalLimit(), request.status());
        Account createdAccount = accountRepository.save(account);
        return createdAccount.getId();
    }

    @Transactional
    public void deleteAccount(Long id) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Account with id " + id + " not found"));

        boolean hasTransactions = transactionRepository.existsByAccountId(id);

        if (hasTransactions) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "The account cannot be deleted because it has transactions.");
        }

        accountRepository.delete(account);
    }

    @Transactional
    // Hibernate's dirty checking will automatically generate and execute
    // the UPDATE SQL statement when the transaction commits—you don't even need an
    // explicit accountRepository.save(x) call.
    public void editAccount(Long id, AccountUpdateRequest request) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Account with id " + id + " not found"));

        if (!account.getVersion().equals(request.version())) {
            throw new ObjectOptimisticLockingFailureException(Account.class, id);
        }
        account.update(request.ownerName(), request.withdrawalLimit(), request.status());
    }

    @Transactional(readOnly = true)
    public byte[] exportAccountsCsv() {
        List<AccountResponse> accounts = accountRepository.findAll(Sort.by("id"))
                .stream().map(AccountResponse::from).toList();
        return accountCsvExporter.export(accounts);
    }
}
