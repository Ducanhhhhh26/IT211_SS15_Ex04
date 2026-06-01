package springboot.ex04.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import springboot.ex04.entity.AppRole;
import springboot.ex04.entity.AppUser;
import springboot.ex04.repository.RoleRepository;
import springboot.ex04.repository.UserRepository;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedUsers(RoleRepository roleRepository,
                                UserRepository userRepository,
                                PasswordEncoder passwordEncoder) {
        return args -> {
            AppRole userRole = roleRepository.findByName("USER")
                    .orElseGet(() -> roleRepository.save(new AppRole("USER")));
            AppRole librarianRole = roleRepository.findByName("LIBRARIAN")
                    .orElseGet(() -> roleRepository.save(new AppRole("LIBRARIAN")));
            AppRole adminRole = roleRepository.findByName("ADMIN")
                    .orElseGet(() -> roleRepository.save(new AppRole("ADMIN")));

            if (!userRepository.existsByUsername("admin")) {
                AppUser admin = new AppUser("admin", passwordEncoder.encode("Admin@123"));
                admin.addRole(userRole);
                admin.addRole(librarianRole);
                admin.addRole(adminRole);
                userRepository.save(admin);
            }

            if (!userRepository.existsByUsername("librarian")) {
                AppUser librarian = new AppUser("librarian", passwordEncoder.encode("Librarian@123"));
                librarian.addRole(userRole);
                librarian.addRole(librarianRole);
                userRepository.save(librarian);
            }

            if (!userRepository.existsByUsername("student")) {
                AppUser student = new AppUser("student", passwordEncoder.encode("Student@123"));
                student.addRole(userRole);
                userRepository.save(student);
            }
        };
    }
}

