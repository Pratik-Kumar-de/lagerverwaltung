package de.lagerverwaltung;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class LagerApplicationTests {

    // fails if the Spring configuration or the database connection is broken
    @Test
    void contextLoads() {
    }
}
