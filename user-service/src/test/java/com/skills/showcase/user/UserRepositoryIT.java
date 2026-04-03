package com.skills.showcase.user;

import static org.assertj.core.api.Assertions.assertThat;

import com.skills.showcase.user.config.QueryDslConfig;
import com.skills.showcase.user.domain.AppUser;
import com.skills.showcase.user.repo.UserRepository;
import com.skills.showcase.user.repo.UserSpecifications;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@DataJpaTest
@Testcontainers(disabledWithoutDocker = true)
@Import(QueryDslConfig.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@TestPropertySource(
        properties = {
            "spring.jpa.hibernate.ddl-auto=create-drop",
            "spring.flyway.enabled=false"
        })
class UserRepositoryIT {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @DynamicPropertySource
    static void registerProps(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private UserRepository userRepository;

    @Test
    void queryDsl_findByEmailDomain() {
        userRepository.save(AppUser.builder()
                .email("john@skills.com")
                .passwordHash("x")
                .role("USER")
                .displayName("John")
                .createdAt(Instant.now())
                .build());
        userRepository.save(AppUser.builder()
                .email("jane@other.com")
                .passwordHash("x")
                .role("USER")
                .displayName("Jane")
                .createdAt(Instant.now())
                .build());

        List<AppUser> found = userRepository.findByEmailDomain("skills.com");

        assertThat(found).hasSize(1);
        assertThat(found.get(0).getEmail()).isEqualTo("john@skills.com");
    }

    @Test
    void specification_emailContains() {
        userRepository.save(AppUser.builder()
                .email("alpha@test.io")
                .passwordHash("x")
                .role("USER")
                .displayName("A")
                .createdAt(Instant.now())
                .build());

        var spec = UserSpecifications.emailContains("alp");
        List<AppUser> all = userRepository.findAll(spec);

        assertThat(all).hasSize(1);
    }
}
