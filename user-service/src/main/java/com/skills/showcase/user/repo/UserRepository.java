package com.skills.showcase.user.repo;

import com.skills.showcase.user.domain.AppUser;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface UserRepository extends JpaRepository<AppUser, Long>, JpaSpecificationExecutor<AppUser>, UserRepositoryCustom {

    Optional<AppUser> findByEmailIgnoreCase(String email);
}
