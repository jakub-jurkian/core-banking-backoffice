package bank.transaction.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import bank.transaction.Transaction;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    boolean existsByAccountId(Long accountId);

    List<Transaction> findByAccountIdOrderByCreatedAtDesc(Long accountId);

    @Override
    @EntityGraph(attributePaths = "account")
    // @Query("select t from Transaction t join fetch t.account order by t.createdAt desc")
    List<Transaction> findAll();
}
