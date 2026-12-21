package bank.transaction.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import bank.account.Account;
import bank.account.repository.AccountRepository;
import bank.common.NotFoundException;
import bank.transaction.Transaction;
import bank.transaction.TransactionType;
import bank.transaction.dto.TransactionCreateRequest;
import bank.transaction.dto.TransactionResponse;
import bank.transaction.repository.TransactionRepository;

@Service
public class TransactionService {
    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;

    public TransactionService(TransactionRepository transactionRepository, AccountRepository accountRepository) {
        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> getTransactions(Long accountId) {
        accountRepository.findById(accountId)
                .orElseThrow(() -> new NotFoundException("Account with id " + accountId + " not found"));

        return transactionRepository.findByAccountIdOrderByCreatedAtDesc(accountId).stream()
                .map(TransactionResponse::from).toList();
    }

    @Transactional
    public Long addTransaction(Long accountId, TransactionCreateRequest req) {

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new NotFoundException("Account with id " + accountId + " not found"));

        Transaction newTransaction = new Transaction(account, req.type(), req.amount(), req.title());
        Transaction createdTransaction = transactionRepository.save(newTransaction);
        if (req.type() == TransactionType.DEPOSIT) {
            account.deposit(req.amount());
        } else {
            account.withdraw(req.amount());
        }

        return createdTransaction.getId();
    }
}
