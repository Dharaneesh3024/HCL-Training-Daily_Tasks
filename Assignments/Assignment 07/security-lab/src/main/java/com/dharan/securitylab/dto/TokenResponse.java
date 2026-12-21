package com.dharan.securitylab.dto;

public record TokenResponse(String accessToken, String tokenType, long expiresInSeconds, String refreshToken) {
}
