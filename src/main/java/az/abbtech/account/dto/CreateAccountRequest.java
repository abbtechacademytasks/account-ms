package az.abbtech.account.dto;

import az.abbtech.account.entity.Currency;
import jakarta.validation.constraints.NotNull;

public record CreateAccountRequest(@NotNull Currency currency) {
}
