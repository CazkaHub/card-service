package com.cazka.card.card.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;

import com.cazka.card.card.domain.model.CardStatus;
import com.cazka.card.card.infrastructure.persistence.CardJpaEntity;
import com.cazka.card.card.infrastructure.persistence.SpringDataCardRepository;
import com.cazka.card.support.TestJwtSupport;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest
@Testcontainers(disabledWithoutDocker = true)
class CardPostgresTestcontainersTest {

    @Container
    static final PostgreSQLContainer POSTGRES =
            new PostgreSQLContainer("postgres:18-alpine")
                    .withDatabaseName("cazka")
                    .withUsername("cazka_test")
                    .withPassword("cazka_test");

    @Autowired private SpringDataCardRepository cardRepository;

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("spring.datasource.driver-class-name", () -> "org.postgresql.Driver");
        registry.add("cazka.security.jwt.public-key", TestJwtSupport::publicKeyPem);
    }

    @Test
    void manualSqlMigrationAndHibernateValidateShouldWorkOnPostgres18() {
        Instant now = Instant.now();
        UUID id = UUID.randomUUID();
        String hash = "cccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccc";
        cardRepository.saveAndFlush(
                new CardJpaEntity(id, hash, 25000L, CardStatus.ACTIVE, null, now, now));
        assertThat(cardRepository.findById(id)).isPresent();
    }
}
