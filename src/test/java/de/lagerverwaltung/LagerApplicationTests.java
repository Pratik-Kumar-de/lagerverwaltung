package de.lagerverwaltung;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class LagerApplicationTests {

    // schlägt fehl, wenn Konfiguration oder DB-Verbindung kaputt sind
    @Test
    void contextLoads() {
    }
}
