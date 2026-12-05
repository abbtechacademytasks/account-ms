package az.abbtech.account.controller;

import az.abbtech.account.config.AccountPrincipal;
import az.abbtech.account.dto.UserResponse;
import az.abbtech.account.service.UserService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@SecurityRequirement(name = "bearerAuth")
public class UserController {
    private final UserService users;

    public UserController(UserService users) {
        this.users = users;
    }

    @GetMapping("/me")
    public UserResponse findMe(@AuthenticationPrincipal AccountPrincipal principal) {
        return users.findMe(principal.userId());
    }

    @GetMapping
    public List<UserResponse> findAll() {
        return users.findAll();
    }
}
