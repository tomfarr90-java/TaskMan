package ru.javarush.app.security.auth;

public record RegisterRequestDTO(String name, String email, String password) {}
