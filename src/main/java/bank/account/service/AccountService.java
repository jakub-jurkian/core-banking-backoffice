package bank.account.service;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import bank.account.Account;
import bank.account.dto.AccountCreateDto;
import bank.account.dto.AccountDto;
import bank.account.dto.AccountEditDto;
import bank.account.repository.AccountRepository;
import bank.common.NotFoundException;
import bank.transaction.repository.TransactionRepository;

@Service
public class AccountService {
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public AccountService(AccountRepository accountRepository, TransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional(readOnly = true)
    public List<AccountDto> getAccounts() {
        List<Account> accounts = accountRepository.findAll(Sort.by(Sort.Direction.ASC, "id"));
        return accounts.stream().map(AccountDto::from).toList();
    }

    @Transactional(readOnly = true)
    public AccountDto getAccount(Long id) {
        return accountRepository.findById(id)
                .map(AccountDto::from)
                .orElseThrow(() -> new NotFoundException("Account with id " + id + " not found"));
    }

    @Transactional
    public Long addAccount(AccountCreateDto req) {
        Account account = new Account(req.ownerName(), req.withdrawalLimit(), req.status());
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
    public void editAccount(Long id, AccountEditDto req) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Account with id " + id + " not found"));

        account.editAccount(req.ownerName(), req.withdrawalLimit(), req.status());
    }
}
