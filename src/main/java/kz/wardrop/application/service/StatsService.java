package kz.wardrop.application.service;

import kz.wardrop.application.dto.StatsDto;
import kz.wardrop.domain.entity.Order;
import kz.wardrop.domain.entity.OrderStatus;
import kz.wardrop.domain.entity.Product;
import kz.wardrop.domain.entity.User;
import kz.wardrop.domain.exception.StoreException;

/** Считает статистику для администратора перебором коллекций. */
public class StatsService {
    public static final int LOW_STOCK_THRESHOLD = 5;

    private final StoreService store;
    private final OrderService orders;
    private final AuthService auth;

    public StatsService(StoreService store, OrderService orders, AuthService auth) {
        this.store = store;
        this.orders = orders;
        this.auth = auth;
    }

    public StatsDto load() throws StoreException {
        int units = 0;
        int lowStock = 0;
        double stockValue = 0;
        for (Product product : store.getProducts()) {
            units += product.getStock();
            stockValue += product.getStock() * product.getPrice();
            if (product.getStock() <= LOW_STOCK_THRESHOLD) {
                lowStock++;
            }
        }
        int customers = 0;
        for (User user : auth.getAllUsers()) {
            if ("CUSTOMER".equals(user.getRole())) {
                customers++;
            }
        }
        int orderCount = 0;
        double revenue = 0;
        for (Order order : orders.getAllOrders()) {
            orderCount++;
            if (order.getStatus() == OrderStatus.PAID) {
                revenue += order.getTotal();
            }
        }
        return new StatsDto(store.getProducts().size(), units, stockValue, customers, orderCount, revenue, lowStock);
    }
}
