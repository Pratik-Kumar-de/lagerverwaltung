package de.lagerverwaltung.service;

import de.lagerverwaltung.dto.OrderLineRequest;
import de.lagerverwaltung.dto.OrderRequest;
import de.lagerverwaltung.dto.OrderResponse;
import de.lagerverwaltung.model.Article;
import de.lagerverwaltung.model.CustomerOrder;
import de.lagerverwaltung.model.MovementType;
import de.lagerverwaltung.model.OrderLine;
import de.lagerverwaltung.model.Reservation;
import de.lagerverwaltung.model.Stock;
import de.lagerverwaltung.model.StockMovement;
import de.lagerverwaltung.repository.ArticleRepository;
import de.lagerverwaltung.repository.CustomerOrderRepository;
import de.lagerverwaltung.repository.ReservationRepository;
import de.lagerverwaltung.repository.StockMovementRepository;
import de.lagerverwaltung.repository.StockRepository;
import java.util.Comparator;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private final CustomerOrderRepository orders;
    private final ArticleRepository articles;
    private final StockRepository stocks;
    private final ReservationRepository reservations;
    private final StockMovementRepository movements;

    public OrderService(CustomerOrderRepository orders, ArticleRepository articles, StockRepository stocks,
            ReservationRepository reservations, StockMovementRepository movements) {
        this.orders = orders;
        this.articles = articles;
        this.stocks = stocks;
        this.reservations = reservations;
        this.movements = movements;
    }

    // eine Transaktion: fehlt ein Artikel, wird alles zurückgerollt
    @Transactional
    public OrderResponse create(OrderRequest request) {
        CustomerOrder order = new CustomerOrder(request.customerName());

        // immer gleiche Reihenfolge beim Sperren, sonst Deadlock möglich
        List<OrderLineRequest> sorted = request.lines().stream()
                .sorted(Comparator.comparing(OrderLineRequest::articleId))
                .toList();

        for (OrderLineRequest line : sorted) {
            Article article = articles.findById(line.articleId())
                    .orElseThrow(() -> new NotFoundException("Artikel nicht gefunden: " + line.articleId()));
            order.addLine(article, line.quantity());
        }
        // erst speichern, die Reservierungen brauchen die ids
        orders.save(order);
        order.getLines().forEach(line -> reserve(order, line, request.performedBy()));
        return OrderResponse.from(order);
    }

    private void reserve(CustomerOrder order, OrderLine line, String performedBy) {
        Article article = line.getArticle();
        List<Stock> candidates = stocks.findForReservation(article.getId());

        int available = candidates.stream().mapToInt(Stock::getAvailable).sum();
        if (available < line.getQuantity()) {
            throw new ConflictException("Nicht genug Bestand für " + article.getSku()
                    + ": angefragt " + line.getQuantity() + ", verfügbar " + available);
        }

        // Fach für Fach nehmen, bis die Menge voll ist
        int missing = line.getQuantity();
        for (Stock stock : candidates) {
            int amount = Math.min(missing, stock.getAvailable());
            if (amount == 0) {
                continue;
            }
            stock.reserve(amount);
            reservations.save(new Reservation(line, stock, amount));
            movements.save(new StockMovement(article, stock.getLocation(), order, MovementType.RESERVE,
                    amount, performedBy));
            missing -= amount;
        }
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> findAll() {
        return orders.findAll(Sort.by("id")).stream().map(OrderResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse findById(Long id) {
        return orders.findById(id)
                .map(OrderResponse::from)
                .orElseThrow(() -> new NotFoundException("Auftrag nicht gefunden: " + id));
    }
}
