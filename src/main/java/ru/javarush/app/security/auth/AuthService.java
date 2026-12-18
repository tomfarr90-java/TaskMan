package ru.javarush.app.security.auth;


import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ru.javarush.app.security.JwtService;
import ru.javarush.app.user.User;
import ru.javarush.app.user.UserRepository;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authManager;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService, AuthenticationManager authManager) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authManager = authManager;
    }

    public AuthResponseDTO register(RegisterRequestDTO request) {
        User user = new User(
                request.name(),
                request.email(),
                passwordEncoder.encode(request.password()));
        userRepository.save(user);
        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);
        return new AuthResponseDTO(accessToken,refreshToken);
    }

    public AuthResponseDTO authenticate(AuthRequestDTO request) {
        authManager.authenticate(new UsernamePasswordAuthenticationToken(
                request.email(),
                request.password()));
        User user = userRepository.findByEmail(request.email())
                .orElseThrow();
        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);
        return new AuthResponseDTO(accessToken,refreshToken);
    }
}
