package bank.account.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import bank.account.Account;
import bank.account.dto.AccountDto;
import bank.account.repository.AccountRepository;

@Service
public class AccountService {
    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Transactional(readOnly = true)
    public List<AccountDto> getAccounts() {
        List<Account> accounts = accountRepository.findAll();
        return accounts.stream().map(AccountDto::from).toList();
    }

    @Transactional(readOnly = true)
    public Optional<AccountDto> getAccount(Long id) {
        return accountRepository.findById(id)
                .map(AccountDto::from);
    }
}
