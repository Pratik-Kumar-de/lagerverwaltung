package de.lagerverwaltung.repository;

import de.lagerverwaltung.dto.KpiResponse.HourCount;
import de.lagerverwaltung.dto.KpiResponse.LowStock;
import de.lagerverwaltung.dto.KpiResponse.OrderCount;
import de.lagerverwaltung.dto.KpiResponse.TopArticle;
import de.lagerverwaltung.dto.KpiResponse.ZoneFill;
import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

// nur Auswertungen, deshalb reines SQL statt Entities
@Repository
public class KpiRepository {

    private final JdbcClient jdbc;

    public KpiRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    // generate_series, damit auch Stunden ohne Auftrag mit 0 dabei sind
    public List<HourCount> ordersPerHour() {
        return jdbc.sql("""
                SELECT h AS hour, COUNT(o.id) AS orders
                FROM generate_series(date_trunc('hour', now()) - INTERVAL '23 hours',
                                     date_trunc('hour', now()), INTERVAL '1 hour') AS h
                LEFT JOIN customer_order o
                  ON o.created_at >= h AND o.created_at < h + INTERVAL '1 hour'
                GROUP BY h
                ORDER BY h
                """)
                .query((rs, row) -> new HourCount(rs.getTimestamp("hour").toInstant(), rs.getLong("orders")))
                .list();
    }

    // offen ist alles, was noch nicht fertig ist (NEW und PICKING)
    public OrderCount orderCount() {
        return jdbc.sql("""
                SELECT COUNT(*) FILTER (WHERE status <> 'DONE') AS open,
                       COUNT(*) FILTER (WHERE status = 'DONE') AS finished
                FROM customer_order
                """)
                .query(OrderCount.class)
                .single();
    }

    // LEFT JOIN, ein Artikel ganz ohne Bestand ist auch knapp
    public List<LowStock> lowStock(int limit) {
        return jdbc.sql("""
                SELECT a.sku, a.name, COALESCE(SUM(s.quantity - s.reserved), 0) AS available
                FROM article a
                LEFT JOIN stock s ON s.article_id = a.id
                GROUP BY a.id, a.sku, a.name
                HAVING COALESCE(SUM(s.quantity - s.reserved), 0) < :limit
                ORDER BY available, a.sku
                """)
                .param("limit", limit)
                .query(LowStock.class)
                .list();
    }

    // DISTINCT, weil in einem Fach mehrere Artikel liegen können
    public List<ZoneFill> zoneFill() {
        return jdbc.sql("""
                SELECT l.zone,
                       COUNT(DISTINCT s.location_id) AS used,
                       COUNT(DISTINCT l.id) AS total,
                       ROUND(100.0 * COUNT(DISTINCT s.location_id) / COUNT(DISTINCT l.id), 1) AS percent
                FROM storage_location l
                LEFT JOIN stock s ON s.location_id = l.id AND s.quantity > 0
                GROUP BY l.zone
                ORDER BY l.zone
                """)
                .query(ZoneFill.class)
                .list();
    }

    public List<TopArticle> topArticles() {
        return jdbc.sql("""
                SELECT a.sku, a.name, COUNT(*) AS order_lines
                FROM order_line ol
                JOIN article a ON a.id = ol.article_id
                GROUP BY a.id, a.sku, a.name
                ORDER BY order_lines DESC, a.sku
                LIMIT 10
                """)
                .query(TopArticle.class)
                .list();
    }
}
