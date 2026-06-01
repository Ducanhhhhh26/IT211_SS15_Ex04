package springboot.ex04.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import springboot.ex04.entity.AppUser;

import java.util.Optional;

public interface UserRepository extends JpaRepository<AppUser, Long> {

    Optional<AppUser> findByUsername(String username);

    boolean existsByUsername(String username);
}

