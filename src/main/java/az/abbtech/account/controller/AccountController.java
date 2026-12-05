package az.abbtech.account.controller;

import az.abbtech.account.config.AccountPrincipal;
import az.abbtech.account.dto.AccountResponse;
import az.abbtech.account.dto.CreateAccountRequest;
import az.abbtech.account.service.AccountService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
@SecurityRequirement(name = "bearerAuth")
public class AccountController {
    private final AccountService accounts;

    public AccountController(AccountService accounts) {
        this.accounts = accounts;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AccountResponse create(@AuthenticationPrincipal AccountPrincipal principal,
                                  @Valid @RequestBody CreateAccountRequest request) {
        return accounts.create(principal.userId(), request.currency());
    }

    @GetMapping("/my")
    public List<AccountResponse> findMine(@AuthenticationPrincipal AccountPrincipal principal) {
        return accounts.findMine(principal.userId());
    }

    @GetMapping("/by-number/{accountNumber}")
    public AccountResponse findByNumber(@AuthenticationPrincipal AccountPrincipal principal,
                                        @PathVariable String accountNumber) {
        return accounts.findByNumber(accountNumber, principal);
    }
}
