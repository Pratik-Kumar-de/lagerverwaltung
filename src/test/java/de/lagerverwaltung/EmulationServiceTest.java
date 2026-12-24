package de.lagerverwaltung;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import de.lagerverwaltung.dto.EmulationRequest;
import de.lagerverwaltung.model.Article;
import de.lagerverwaltung.repository.ArticleRepository;
import de.lagerverwaltung.service.ConflictException;
import de.lagerverwaltung.service.EmulationService;
import de.lagerverwaltung.service.OrderService;
import de.lagerverwaltung.service.PickListService;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// mit Mocks, echte Aufträge würden die Testdaten für andere Tests ändern
class EmulationServiceTest {

    private final ArticleRepository articles = mock(ArticleRepository.class);
    private final OrderService orders = mock(OrderService.class);
    private final EmulationService emulation = new EmulationService(articles, orders, mock(PickListService.class));

    private final EmulationRequest fast = new EmulationRequest(1, 600);

    @BeforeEach
    void oneArticle() {
        when(articles.findAll()).thenReturn(List.of(new Article("EMU-1", "Test")));
    }

    @AfterEach
    void stop() {
        emulation.stop();
    }

    @Test
    void rejectedOrdersAreCountedAndItGoesOn() {
        when(orders.create(any())).thenThrow(new ConflictException("leer"));

        emulation.start(fast);

        // dritter Versuch beweist, dass es nach einem Fehler weiterläuft
        verify(orders, timeout(2000).atLeast(3)).create(any());
        assertTrue(emulation.status().rejected() >= 2);
        assertEquals(0, emulation.status().created());
    }

    @Test
    void secondStartIsRejectedUntilStopped() {
        emulation.start(fast);
        assertThrows(ConflictException.class, () -> emulation.start(fast));

        assertFalse(emulation.stop().running());
        assertTrue(emulation.start(fast).running());
    }
}
