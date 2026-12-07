package az.abbtech.account.dto;

public record LoginResponse(String accessToken, String tokenType, long expiresIn) {
}
