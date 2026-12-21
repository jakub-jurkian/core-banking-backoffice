package bank.account.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import bank.account.Account;
import bank.account.AccountStatus;

public interface AccountRepository extends JpaRepository<Account, Long> {
    Page<Account> findByStatus(AccountStatus status, Pageable pageable);
}
