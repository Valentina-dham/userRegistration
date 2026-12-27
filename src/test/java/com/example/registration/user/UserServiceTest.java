package com.example.registration.user;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;

class UserServiceTest {

    private final UserRepository users = mock(UserRepository.class);
    private final PasswordEncoder encoder = mock(PasswordEncoder.class);
    private final UserService service = new UserService(users, encoder);

    @BeforeEach
    void setUp() {
        when(encoder.encode("secret123")).thenReturn("hashed");
        when(users.saveAndFlush(any(User.class))).thenAnswer(call -> call.getArgument(0));
    }

    @Test
    void storesNormalizedDetailsAndAHashedPassword() {
        User user = service.register(request("  Asha ", "Asha@Example.COM", " "));

        assertEquals("Asha", user.getFirstName());
        assertEquals("asha@example.com", user.getEmail());
        assertEquals("hashed", user.getPasswordHash());
        assertNull(user.getPhone());
    }

    @Test
    void rejectsAnEmailThatIsAlreadyRegistered() {
        when(users.existsByEmail("asha@example.com")).thenReturn(true);

        assertThrows(EmailAlreadyRegisteredException.class,
                () -> service.register(request("Asha", "ASHA@example.com", null)));
        verify(users, never()).saveAndFlush(any(User.class));
    }

    @Test
    void reportsATakenEmailWhenTwoSignUpsRace() {
        when(users.existsByEmail("asha@example.com")).thenReturn(false, true);
        when(users.saveAndFlush(any(User.class)))
                .thenThrow(new DataIntegrityViolationException("uk_users_email"));

        assertThrows(EmailAlreadyRegisteredException.class,
                () -> service.register(request("Asha", "asha@example.com", null)));
    }

    private static RegisterRequest request(String firstName, String email, String phone) {
        RegisterRequest request = new RegisterRequest();
        request.setFirstName(firstName);
        request.setLastName("Rao");
        request.setEmail(email);
        request.setPhone(phone);
        request.setPassword("secret123");
        return request;
    }
}
