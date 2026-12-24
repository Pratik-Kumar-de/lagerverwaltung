package de.lagerverwaltung.service;

import de.lagerverwaltung.dto.EmulationRequest;
import de.lagerverwaltung.dto.EmulationStatus;
import de.lagerverwaltung.dto.OrderLineRequest;
import de.lagerverwaltung.dto.OrderRequest;
import de.lagerverwaltung.model.Article;
import de.lagerverwaltung.repository.ArticleRepository;
import jakarta.annotation.PreDestroy;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

// nutzt die gleichen Services wie die API, also gleiche Regeln
@Service
public class EmulationService {

    private static final Logger log = LoggerFactory.getLogger(EmulationService.class);
    private static final String NAME = "Emulator";

    // Zähler pro Lauf, ein alter Lauf soll den neuen nicht verfälschen
    private static class Run {
        final Instant startedAt = Instant.now();
        final ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
        final AtomicInteger created = new AtomicInteger();
        final AtomicInteger rejected = new AtomicInteger();
        final AtomicInteger finished = new AtomicInteger();
        Instant endsAt;
    }

    private final ArticleRepository articles;
    private final OrderService orders;
    private final PickListService pickLists;
    private Run run;

    public EmulationService(ArticleRepository articles, OrderService orders, PickListService pickLists) {
        this.articles = articles;
        this.orders = orders;
        this.pickLists = pickLists;
    }

    // synchronized: zwei Starts gleichzeitig dürfen nicht beide durchkommen
    public synchronized EmulationStatus start(EmulationRequest request) {
        if (isRunning()) {
            throw new ConflictException("Die Emulation läuft schon");
        }
        List<Long> ids = new ArrayList<>(articles.findAll().stream().map(Article::getId).toList());
        if (ids.isEmpty()) {
            throw new ConflictException("Es gibt keine Artikel");
        }
        // gemischt, damit die Bestseller auch mal hinten liegen
        Collections.shuffle(ids);

        Run newRun = new Run();
        newRun.endsAt = newRun.startedAt.plus(Duration.ofMinutes(request.durationMinutes()));
        long pause = 60_000 / request.ordersPerMinute();
        newRun.executor.scheduleAtFixedRate(() -> tick(newRun, ids), 0, pause, TimeUnit.MILLISECONDS);
        run = newRun;
        return status();
    }

    public synchronized EmulationStatus stop() {
        if (run != null) {
            // shutdown lässt den aktuellen Auftrag noch fertig laufen
            run.executor.shutdown();
        }
        return status();
    }

    public synchronized EmulationStatus status() {
        if (run == null) {
            return new EmulationStatus(false, null, null, 0, 0, 0);
        }
        return new EmulationStatus(isRunning(), run.startedAt, run.endsAt, run.created.get(),
                run.rejected.get(), run.finished.get());
    }

    // sonst läuft der Thread beim Beenden der App weiter
    @PreDestroy
    void shutdown() {
        stop();
    }

    private boolean isRunning() {
        return run != null && !run.executor.isShutdown();
    }

    private void tick(Run current, List<Long> ids) {
        if (Instant.now().isAfter(current.endsAt)) {
            current.executor.shutdown();
            return;
        }
        try {
            Long orderId = orders.create(new OrderRequest(NAME, NAME, randomLines(ids))).id();
            current.created.incrementAndGet();
            Long pickListId = pickLists.create(orderId).id();
            pickLists.confirm(pickListId, NAME);
            current.finished.incrementAndGet();
        } catch (ConflictException e) {
            // nicht genug Bestand ist normal, einfach weiter
            current.rejected.incrementAndGet();
        } catch (RuntimeException e) {
            // ohne catch würde der Executor still aufhören
            log.error("Fehler in der Emulation", e);
        }
    }

    // 1 bis 3 Positionen, jeder Artikel nur einmal
    private List<OrderLineRequest> randomLines(List<Long> ids) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        int count = Math.min(random.nextInt(1, 4), ids.size());
        Set<Long> chosen = new LinkedHashSet<>();
        while (chosen.size() < count) {
            // hoch 3: kleine Indizes kommen viel öfter, so entstehen A-Artikel
            int index = (int) (Math.pow(random.nextDouble(), 3) * ids.size());
            chosen.add(ids.get(index));
        }
        return chosen.stream().map(id -> new OrderLineRequest(id, random.nextInt(1, 4))).toList();
    }
}
