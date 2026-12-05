package ma.evalsmart.identity.auth;

import java.util.UUID;
import ma.evalsmart.identity.auth.AuthDtos.*;
import ma.evalsmart.identity.security.JwtService;
import ma.evalsmart.identity.user.Role;
import ma.evalsmart.identity.user.User;
import ma.evalsmart.identity.user.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final long expirationMinutes;

    public AuthService(UserRepository users, PasswordEncoder encoder, JwtService jwt,
                       @Value("${app.jwt.expiration-minutes}") long expirationMinutes) {
        this.users = users;
        this.encoder = encoder;
        this.jwt = jwt;
        this.expirationMinutes = expirationMinutes;
    }

    public UserResponse register(RegisterRequest r) {
        if (r.role() == Role.ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Création d'un administrateur interdite");
        }
        if (users.existsByEmail(r.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email déjà utilisé");
        }
        User u = users.save(new User(r.email(), encoder.encode(r.password()), r.fullName(), r.role()));
        return toResponse(u);
    }

    public TokenResponse login(LoginRequest r) {
        User u = users.findByEmail(r.email())
                .filter(x -> encoder.matches(r.password(), x.getPasswordHash()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Identifiants invalides"));
        return new TokenResponse(jwt.generate(u), "Bearer", expirationMinutes);
    }

    public UserResponse me(String userId) {
        return users.findById(UUID.fromString(userId)).map(this::toResponse)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private UserResponse toResponse(User u) {
        return new UserResponse(u.getId().toString(), u.getEmail(), u.getFullName(), u.getRole());
    }
}
