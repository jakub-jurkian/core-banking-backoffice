package bank.transaction.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import bank.transaction.dto.TransactionCreateRequest;
import bank.transaction.dto.TransactionResponse;
import bank.transaction.service.TransactionService;
import jakarta.validation.Valid;

@RestController
public class TransactionController {
    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping("/api/accounts/{accountId}/transactions")
    public ResponseEntity<List<TransactionResponse>> getTransactions(@PathVariable Long accountId) {
        return ResponseEntity.ok(transactionService.getTransactions(accountId));
    }

    @PostMapping("/api/accounts/{accountId}/transactions")
    public ResponseEntity<Void> addTransaction(@PathVariable Long accountId,
            @RequestBody @Valid TransactionCreateRequest req) {
        transactionService.addTransaction(accountId, req);
        return ResponseEntity.created(URI.create("/api/accounts/" + accountId + "/transactions"))
                .build();
    }
}
