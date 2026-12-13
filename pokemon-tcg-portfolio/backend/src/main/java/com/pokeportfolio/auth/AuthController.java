package com.pokeportfolio.auth;

import com.pokeportfolio.common.DuplicateResourceException;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
  private final AppUserRepository users;
  private final PasswordEncoder encoder;
  private final JwtService jwt;

  public AuthController(AppUserRepository users, PasswordEncoder encoder, JwtService jwt) {
    this.users = users; this.encoder = encoder; this.jwt = jwt;
  }

  @PostMapping("/register")
  @ResponseStatus(HttpStatus.CREATED)
  public AuthResponse register(@Valid @RequestBody AuthRequest request) {
    String email = request.email().trim().toLowerCase(java.util.Locale.ROOT);
    if (users.existsByEmailIgnoreCase(email)) throw new DuplicateResourceException("Email already registered");
    try {
      AppUser user = users.save(new AppUser(email, encoder.encode(request.password())));
      return new AuthResponse(jwt.issue(user), user.getId(), user.getEmail());
    } catch (DataIntegrityViolationException ex) {
      throw new DuplicateResourceException("Email already registered");
    }
  }

  @PostMapping("/login")
  public AuthResponse login(@Valid @RequestBody AuthRequest request) {
    String email = request.email().trim().toLowerCase(java.util.Locale.ROOT);
    AppUser user = users.findByEmailIgnoreCase(email)
        .orElseThrow(() -> new org.springframework.security.authentication.BadCredentialsException("Invalid credentials"));
    if (!encoder.matches(request.password(), user.getPasswordHash())) {
      throw new org.springframework.security.authentication.BadCredentialsException("Invalid credentials");
    }
    return new AuthResponse(jwt.issue(user), user.getId(), user.getEmail());
  }
}
