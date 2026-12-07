package az.abbtech.account.service;

import az.abbtech.account.config.AccountPrincipal;
import az.abbtech.account.dto.AccountResponse;
import az.abbtech.account.entity.Account;
import az.abbtech.account.entity.Currency;
import az.abbtech.account.entity.Role;
import az.abbtech.account.entity.User;
import az.abbtech.account.repository.AccountRepository;
import az.abbtech.account.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@Service
public class AccountService {
    private final AccountRepository accounts;
    private final UserRepository users;

    public AccountService(AccountRepository accounts, UserRepository users) {
        this.accounts = accounts;
        this.users = users;
    }

    @Transactional
    public AccountResponse create(long userId, Currency currency) {
        User owner = users.findById(userId).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        String accountNumber = String.format(Locale.ROOT, "AZ%016d", accounts.nextNumber());
        return AccountResponse.from(accounts.save(new Account(accountNumber, currency, owner)));
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> findMine(long userId) {
        return accounts.findAllByUserIdOrderByIdAsc(userId)
                .stream().map(AccountResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public AccountResponse findByNumber(String number, AccountPrincipal principal) {
        Account account = accounts.findByAccountNumber(number).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Hesab tapılmadı: " + number));

        if (principal.role() != Role.ADMIN && account.getUser().getId() != principal.userId()) {
            throw new AccessDeniedException("You do not own this account");
        }
        return AccountResponse.from(account);
    }
}
