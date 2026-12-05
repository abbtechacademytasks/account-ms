package az.abbtech.account.dto;

import jakarta.servlet.http.HttpServletRequest;

import java.time.Instant;

public record ApiError(int status, String message, Instant timestamp, String path) {
    public static ApiError of(int status, String message, HttpServletRequest request) {
        return new ApiError(status, message, Instant.now(), request.getRequestURI());
    }
}
