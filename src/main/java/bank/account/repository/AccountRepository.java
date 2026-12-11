package bank.account.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import bank.account.Account;

public interface AccountRepository extends JpaRepository<Account, Long> {
    
}
