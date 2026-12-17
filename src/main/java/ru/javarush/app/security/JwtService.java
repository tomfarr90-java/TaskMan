package ru.javarush.app.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

    public String generateAccessToken(UserDetails userDetails) {
        return Jwts.builder()
                .;
    }

    public void generateRefreshToken(UserDetails userDetails) {

    }

    public void extractUsername(String token) {

    }

    public void isAccessTokenValid(String token,UserDetails userDetails) {

    }

    public void isRefreshTokenValid(String token,UserDetails userDetails) {

    }
}
