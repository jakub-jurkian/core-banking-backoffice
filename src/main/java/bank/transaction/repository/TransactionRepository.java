package bank.transaction.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import bank.transaction.Transaction;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    boolean existsByAccountId(Long accountId);
}
