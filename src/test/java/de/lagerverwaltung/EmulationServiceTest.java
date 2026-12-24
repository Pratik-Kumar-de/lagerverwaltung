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
import de.lagerverwaltung.dto.OrderResponse;
import de.lagerverwaltung.dto.PickListResponse;
import de.lagerverwaltung.model.Article;
import de.lagerverwaltung.model.OrderStatus;
import de.lagerverwaltung.model.PickListStatus;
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
    private final PickListService pickLists = mock(PickListService.class);
    private final EmulationService emulation = new EmulationService(articles, orders, pickLists);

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

    // Auftrag, Pickliste, bestätigen: alle drei mit der richtigen id
    @Test
    void successfulOrderIsPickedAndConfirmed() {
        when(orders.create(any()))
                .thenReturn(new OrderResponse(1L, "Emulator", OrderStatus.NEW, null, null, List.of()));
        when(pickLists.create(1L))
                .thenReturn(new PickListResponse(7L, 1L, PickListStatus.OPEN, null, null, 0, 0, List.of()));

        emulation.start(fast);

        // beim zweiten confirm ist der erste Auftrag sicher fertig gezählt
        verify(pickLists, timeout(2000).atLeast(2)).confirm(7L, "Emulator");
        assertTrue(emulation.status().finished() >= 1);
        assertTrue(emulation.status().created() >= 1);
        assertEquals(0, emulation.status().rejected());
    }

    @Test
    void secondStartIsRejectedUntilStopped() {
        emulation.start(fast);
        assertThrows(ConflictException.class, () -> emulation.start(fast));

        assertFalse(emulation.stop().running());
        assertTrue(emulation.start(fast).running());
    }
}
