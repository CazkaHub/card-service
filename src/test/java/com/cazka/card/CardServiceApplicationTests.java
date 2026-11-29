package com.cazka.card;

import com.cazka.card.support.TestJwtSupport;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@SpringBootTest
class CardServiceApplicationTests {

    @DynamicPropertySource
    static void registerJwtPublicKey(DynamicPropertyRegistry registry) {
        registry.add("cazka.security.jwt.public-key", TestJwtSupport::publicKeyPem);
    }

    @Test
    void contextLoads() {}
}
