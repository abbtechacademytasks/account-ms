package az.abbtech.account.service;

import az.abbtech.account.dto.LoginRequest;
import az.abbtech.account.dto.LoginResponse;
import az.abbtech.account.dto.RegisterRequest;
import az.abbtech.account.dto.UserResponse;
import az.abbtech.account.entity.User;
import az.abbtech.account.repository.UserRepository;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

@Service
public class UserService {
    private static final String DUMMY_HASH = "$2b$10$XT/MAIpalbXRZKvpWqb7XOeMBTovGITVBVpwQB2ulLbQ1d.NZV/WW";

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final JwtService tokens;

    public UserService(UserRepository users, PasswordEncoder passwordEncoder, JwtService tokens) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.tokens = tokens;
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        checkPasswordBytes(request.password());
        User user = new User(request.firstName().strip(), request.lastName().strip(),
                normalizeEmail(request.email()), passwordEncoder.encode(request.password()));
        try {
            return UserResponse.from(users.saveAndFlush(user));
        } catch (DataIntegrityViolationException ex) {
            if (ex.getCause() instanceof ConstraintViolationException constraint
                    && "users_email_key".equals(constraint.getConstraintName())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
            }
            throw ex;
        }
    }

    public LoginResponse login(LoginRequest request) {
        checkPasswordBytes(request.password());
        User user = users.findByEmail(normalizeEmail(request.email())).orElse(null);
        String hash = user == null ? DUMMY_HASH : user.getPassword();
        if (!passwordEncoder.matches(request.password(), hash) || user == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }
        return new LoginResponse(tokens.issue(user), "Bearer", JwtService.EXPIRES_IN_SECONDS);
    }

    @Transactional(readOnly = true)
    public UserResponse findMe(long userId) {
        return UserResponse.from(users.findById(userId).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found")));
    }

    @Transactional(readOnly = true)
    public List<UserResponse> findAll() {
        return users.findAllByOrderByIdAsc().stream().map(UserResponse::from).toList();
    }

    private static String normalizeEmail(String email) {
        return email.toLowerCase(Locale.ROOT);
    }

    private static void checkPasswordBytes(String password) {
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password must not exceed 72 UTF-8 bytes");
        }
    }
}
