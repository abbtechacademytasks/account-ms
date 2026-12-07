package az.abbtech.account.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "accounts")
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "account_number", nullable = false, length = 20)
    private String accountNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 3)
    private Currency currency;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balance;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AccountStatus status;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected Account() {
    }

    public Account(String accountNumber, Currency currency, User user) {
        this.accountNumber = accountNumber;
        this.currency = currency;
        this.user = user;
        this.balance = BigDecimal.ZERO.setScale(2);
        this.status = AccountStatus.ACTIVE;
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }

    public String getAccountNumber() { return accountNumber; }

    public Currency getCurrency() { return currency; }

    public BigDecimal getBalance() { return balance; }

    public AccountStatus getStatus() { return status; }

    public User getUser() { return user; }

    public Instant getCreatedAt() { return createdAt; }
}
