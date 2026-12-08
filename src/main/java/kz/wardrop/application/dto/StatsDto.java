package kz.wardrop.application.dto;

/** Сводные цифры для карточек статистики. */
public class StatsDto {
    private final int products;
    private final int unitsInStock;
    private final double stockValue;
    private final int customers;
    private final int orders;
    private final double revenue;
    private final int lowStock;

    public StatsDto(int products, int unitsInStock, double stockValue, int customers,
                    int orders, double revenue, int lowStock) {
        this.products = products;
        this.unitsInStock = unitsInStock;
        this.stockValue = stockValue;
        this.customers = customers;
        this.orders = orders;
        this.revenue = revenue;
        this.lowStock = lowStock;
    }

    public int getProducts() {
        return products;
    }

    public int getUnitsInStock() {
        return unitsInStock;
    }

    public double getStockValue() {
        return stockValue;
    }

    public int getCustomers() {
        return customers;
    }

    public int getOrders() {
        return orders;
    }

    public double getRevenue() {
        return revenue;
    }

    public int getLowStock() {
        return lowStock;
    }
}
