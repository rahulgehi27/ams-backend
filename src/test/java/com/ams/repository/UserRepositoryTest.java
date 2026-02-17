package com.ams.repository;

import com.ams.entity.Role;
import com.ams.entity.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Repository-layer integration test using @DataJpaTest slice.
 * Uses the test profile (H2 or Testcontainers depending on config).
 */
@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    @DisplayName("findByEmail — returns user when exists")
    void findByEmail_whenUserExists_returnsUser() {
        User user = new User("John", "Doe", "john@test.com", "encoded-pwd", Role.USER);
        userRepository.save(user);

        Optional<User> found = userRepository.findByEmail("john@test.com");

        assertThat(found).isPresent();
        assertThat(found.get().getEmail()).isEqualTo("john@test.com");
    }

    @Test
    @DisplayName("findByEmail — returns empty when not found")
    void findByEmail_whenUserNotExists_returnsEmpty() {
        Optional<User> found = userRepository.findByEmail("nobody@test.com");

        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("existsByEmail — returns true for existing email")
    void existsByEmail_whenExists_returnsTrue() {
        User user = new User("Jane", "Doe", "jane@test.com", "encoded-pwd", Role.USER);
        userRepository.save(user);

        assertThat(userRepository.existsByEmail("jane@test.com")).isTrue();
    }
}
