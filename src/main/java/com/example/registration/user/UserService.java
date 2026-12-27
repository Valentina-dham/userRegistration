package com.example.registration.user;

import java.time.Instant;
import java.util.Locale;
import java.util.Optional;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository users, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    public User register(RegisterRequest request) {
        String email = normalizeEmail(request.getEmail());
        if (users.existsByEmail(email)) {
            throw new EmailAlreadyRegisteredException();
        }

        User user = new User(
                request.getFirstName().trim(),
                request.getLastName().trim(),
                email,
                blankToNull(request.getPhone()),
                passwordEncoder.encode(request.getPassword()),
                Instant.now());
        try {
            return users.saveAndFlush(user);
        } catch (DataIntegrityViolationException e) {
            // Two sign-ups with the same email can both pass the check above;
            // the unique constraint stops the second one here.
            if (users.existsByEmail(email)) {
                throw new EmailAlreadyRegisteredException();
            }
            throw e;
        }
    }

    public Optional<User> findByEmail(String email) {
        return users.findByEmail(normalizeEmail(email));
    }

    private static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private static String blankToNull(String value) {
        return value == null || value.trim().isEmpty() ? null : value.trim();
    }
}
