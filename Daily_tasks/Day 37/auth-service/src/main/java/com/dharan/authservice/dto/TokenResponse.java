package com.dharan.authservice.dto;

public record TokenResponse(String accessToken, String tokenType, long expiresIn) {
}
