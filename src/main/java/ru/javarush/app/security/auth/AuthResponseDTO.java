package ru.javarush.app.security.auth;

public record AuthResponseDTO(String accessToken, String refreshToken) {}
