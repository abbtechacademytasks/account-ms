package az.abbtech.account.config;

import az.abbtech.account.entity.Role;

public record AccountPrincipal(long userId, String email, Role role) {
}
