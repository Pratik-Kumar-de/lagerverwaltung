package de.lagerverwaltung.service;

import de.lagerverwaltung.dto.KpiResponse;
import de.lagerverwaltung.repository.KpiRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class KpiService {

    private final KpiRepository kpis;

    public KpiService(KpiRepository kpis) {
        this.kpis = kpis;
    }

    @Transactional(readOnly = true)
    public KpiResponse collect(int lowStockLimit) {
        return new KpiResponse(kpis.ordersPerHour(), kpis.orderCount(), kpis.lowStock(lowStockLimit),
                kpis.zoneFill(), kpis.topArticles());
    }
}
