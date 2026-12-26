package bank.account.controller;

import java.net.URI;
import java.nio.charset.StandardCharsets;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import bank.account.AccountStatus;
import bank.account.dto.AccountCreateRequest;
import bank.account.dto.AccountResponse;
import bank.account.dto.AccountUpdateRequest;
import bank.account.service.AccountService;
import jakarta.validation.Valid;

@RequestMapping("/api/accounts")
@RestController
public class AccountController {
    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping
    public ResponseEntity<PagedModel<AccountResponse>> getAccounts(@RequestParam(required = false) AccountStatus status,
            @PageableDefault(sort = "id") Pageable pageable) {
        return ResponseEntity.ok(new PagedModel<>(accountService.getAllAccounts(status, pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AccountResponse> getAccount(@PathVariable Long id) {
        return ResponseEntity.ok(accountService.getAccount(id));
    }

    @PostMapping
    public ResponseEntity<Void> createAccount(@RequestBody @Valid AccountCreateRequest request) {
        Long accountId = accountService.addAccount(request);
        return ResponseEntity.created(URI.create("/api/accounts/" + accountId)).build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAccount(@PathVariable Long id) {
        accountService.deleteAccount(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> updateAccount(@PathVariable Long id, @RequestBody @Valid AccountUpdateRequest request) {
        accountService.editAccount(id, request);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> exportAccounts() {
        return ResponseEntity.ok()
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename("accounts.csv").build().toString())
                .body(accountService.exportAccountsCsv());
    }
}
