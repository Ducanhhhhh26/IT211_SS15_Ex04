package springboot.ex04;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import springboot.ex04.repository.UserRepository;
import springboot.ex04.service.CustomUserDetailsService;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class SecuritySetupTests {

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void loadsAdminFromDatabaseWithMultipleRoles() {
        UserDetails userDetails = userDetailsService.loadUserByUsername("admin");

        assertThat(userDetails.getUsername()).isEqualTo("admin");
        assertThat(userDetails.getAuthorities())
                .extracting("authority")
                .contains("ROLE_USER", "ROLE_LIBRARIAN", "ROLE_ADMIN");
        assertThat(passwordEncoder.matches("Admin@123", userDetails.getPassword())).isTrue();
        assertThat(userRepository.existsByUsername("admin")).isTrue();
    }
}

