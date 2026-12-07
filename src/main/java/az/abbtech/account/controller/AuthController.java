package az.abbtech.account.controller;

import az.abbtech.account.dto.LoginRequest;
import az.abbtech.account.dto.LoginResponse;
import az.abbtech.account.dto.RegisterRequest;
import az.abbtech.account.dto.UserResponse;
import az.abbtech.account.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserService users;

    public AuthController(UserService users) {
        this.users = users;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest request) {
        return users.register(request);
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return users.login(request);
    }
}
