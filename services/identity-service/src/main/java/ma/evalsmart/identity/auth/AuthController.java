package ma.evalsmart.identity.auth;

import jakarta.validation.Valid;
import ma.evalsmart.identity.auth.AuthDtos.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService service;

    public AuthController(AuthService service) { this.service = service; }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest r) { return service.register(r); }

    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest r) { return service.login(r); }

    @GetMapping("/me")
    public UserResponse me(Authentication auth) { return service.me((String) auth.getPrincipal()); }
}
