package kz.wardrop.application.dto;

import kz.wardrop.domain.entity.Product;

import java.time.LocalDateTime;
import java.util.List;

/** Результат одной проверки монитора остатков. */
public class LowStockReport {
    private final List<Product> lowStock;
    private final List<Product> newlyLow;
    private final int threshold;
    private final LocalDateTime checkedAt;

    public LowStockReport(List<Product> lowStock, List<Product> newlyLow, int threshold, LocalDateTime checkedAt) {
        this.lowStock = lowStock;
        this.newlyLow = newlyLow;
        this.threshold = threshold;
        this.checkedAt = checkedAt;
    }

    public List<Product> getLowStock() {
        return lowStock;
    }

    public List<Product> getNewlyLow() {
        return newlyLow;
    }

    public int getThreshold() {
        return threshold;
    }

    public LocalDateTime getCheckedAt() {
        return checkedAt;
    }
}
