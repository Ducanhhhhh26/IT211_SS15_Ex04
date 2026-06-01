package springboot.ex04.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import springboot.ex04.entity.AppRole;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<AppRole, Long> {

    Optional<AppRole> findByName(String name);

    boolean existsByName(String name);
}

