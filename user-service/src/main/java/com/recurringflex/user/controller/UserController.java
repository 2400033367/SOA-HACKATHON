
package com.recurringflex.user.controller;

import com.recurringflex.user.entity.User;
import com.recurringflex.user.repository.UserRepository;
import com.recurringflex.user.security.JwtService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserRepository repository;
    private final JwtService jwtService;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public UserController(UserRepository repository, JwtService jwtService) {
        this.repository = repository;
        this.jwtService = jwtService;
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody User user) {

        if (user.getName() == null || user.getEmail() == null
                || user.getPassword() == null
                || user.getName().isBlank() || user.getEmail().isBlank()
                || user.getPassword().length() < 8) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Invalid user details"));
        }

        String email = user.getEmail().trim().toLowerCase();

        if (repository.existsByEmail(email)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "Email already registered"));
        }

        user.setId(null);
        user.setEmail(email);
        user.setPassword(encoder.encode(user.getPassword()));

        User saved = repository.save(user);
        saved.setPassword(null);

        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody User user) {

        String email = user.getEmail().trim().toLowerCase();

        User existing = repository.findByEmail(email).orElse(null);

        if (existing == null ||
                !encoder.matches(user.getPassword(), existing.getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid email or password"));
        }

        String token = jwtService.generateToken(email);
        existing.setPassword(null);

        return ResponseEntity.ok(Map.of(
                "token", token,
                "tokenType", "Bearer",
                "expiresIn", 3600,
                "user", existing
        ));
    }

    @GetMapping
    public List<User> getAll() {
        List<User> users = repository.findAll();
        users.forEach(u -> u.setPassword(null));
        return users;
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        return repository.findById(id).map(u -> {
            u.setPassword(null);
            return ResponseEntity.ok(u);
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }
}
