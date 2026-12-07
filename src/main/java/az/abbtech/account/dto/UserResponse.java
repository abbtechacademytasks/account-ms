package az.abbtech.account.dto;

import az.abbtech.account.entity.Role;
import az.abbtech.account.entity.User;
import java.time.Instant;

public record UserResponse(
        Long id, String firstName, String lastName, String email, Role role, Instant createdAt) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getFirstName(), user.getLastName(),
                user.getEmail(), user.getRole(), user.getCreatedAt());
    }
}
