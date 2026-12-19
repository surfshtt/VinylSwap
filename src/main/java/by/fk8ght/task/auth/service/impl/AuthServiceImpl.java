package by.fk8ght.task.auth.service.impl;

import by.fk8ght.task.auth.model.dto.CredentialsRequestDTO;
import by.fk8ght.task.auth.model.dto.TokenResponseDTO;
import by.fk8ght.task.auth.model.entity.User;
import by.fk8ght.task.auth.repository.UserRepository;
import by.fk8ght.task.auth.service.AuthService;
import by.fk8ght.task.exception.BadRequestException;
import by.fk8ght.task.exception.ConflictException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;

    @Transactional
    @Override
    public TokenResponseDTO register(CredentialsRequestDTO request) {
        validatePasswordSize(request.getPassword());
        User user = new User();
        user.setUsername(request.getUsername().toLowerCase(Locale.ROOT));
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        try {
            repository.saveAndFlush(user);
        } catch (DataIntegrityViolationException ex) {
            throw new ConflictException("Логин уже занят");
        }
        return createToken(user);
    }

    @Override
    public TokenResponseDTO login(CredentialsRequestDTO request) {
        validatePasswordSize(request.getPassword());
        User user = repository.findByUsername(request.getUsername().toLowerCase(Locale.ROOT))
                .filter(account -> passwordEncoder.matches(request.getPassword(), account.getPassword()))
                .orElseThrow(() -> new BadCredentialsException("Неверный логин или пароль"));
        return createToken(user);
    }

    private TokenResponseDTO createToken(User user) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(user.getUsername())
                .issuedAt(now)
                .expiresAt(now.plus(8, ChronoUnit.HOURS))
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        Jwt token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims));
        return new TokenResponseDTO(user.getUsername(), token.getTokenValue());
    }

    private void validatePasswordSize(String password) {
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new BadRequestException("Пароль длиннее 72 байт");
        }
    }
}
