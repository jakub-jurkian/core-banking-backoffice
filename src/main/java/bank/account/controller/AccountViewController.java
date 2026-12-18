package bank.account.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import bank.account.AccountStatus;
import bank.account.service.AccountService;
import jakarta.validation.Valid;
import bank.account.dto.AccountCreateDto;

@Controller
@RequestMapping("/accounts")
public class AccountViewController {
    private final AccountService accountService;

    public AccountViewController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping
    public String listAccounts(Model model) {
        model.addAttribute("accounts", accountService.getAccounts());
        return "accounts"; // renders src/main/resources/templates/accounts.html
    }

    @GetMapping("/new")
    public String showForm(Model model) {
        model.addAttribute("account", new AccountCreateDto("", null, null));
        model.addAttribute("statuses", AccountStatus.values());
        return "account-form";
    }

    @PostMapping
    public String addAccount(
            @Valid @ModelAttribute("account") AccountCreateDto request,
            BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("statuses", AccountStatus.values());
            return "account-form"; // re-renders the form with validation messages
        }
        accountService.addAccount(request);
        return "redirect:/accounts"; // prevents duplicate submits on browser refresh
    }
}
