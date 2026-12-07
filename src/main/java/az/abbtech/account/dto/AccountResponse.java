package az.abbtech.account.dto;

import az.abbtech.account.entity.Account;
import az.abbtech.account.entity.AccountStatus;
import az.abbtech.account.entity.Currency;
import java.math.BigDecimal;
import java.time.Instant;

public record AccountResponse(
        Long id, String accountNumber, AccountStatus status, Currency currency,
        BigDecimal balance, Long userId, Instant createdAt) {

    public static AccountResponse from(Account account) {
        return new AccountResponse(account.getId(), account.getAccountNumber(), account.getStatus(),
                account.getCurrency(), account.getBalance(), account.getUser().getId(), account.getCreatedAt());
    }
}
