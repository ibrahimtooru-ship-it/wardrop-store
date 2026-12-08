package kz.wardrop;

import kz.wardrop.application.event.EventBus;
import kz.wardrop.application.service.AuthService;
import kz.wardrop.application.service.OrderService;
import kz.wardrop.application.service.StatsService;
import kz.wardrop.application.service.StoreService;
import kz.wardrop.application.task.LowStockMonitor;
import kz.wardrop.domain.repository.OrderRepository;
import kz.wardrop.domain.repository.ProductRepository;
import kz.wardrop.domain.repository.UserRepository;
import kz.wardrop.infrastructure.datasource.DatabaseConfig;
import kz.wardrop.infrastructure.repository.OrderRepositoryImpl;
import kz.wardrop.infrastructure.repository.ProductRepositoryImpl;
import kz.wardrop.infrastructure.repository.UserRepositoryImpl;
import kz.wardrop.infrastructure.security.Sha256PasswordEncoder;

/**
 * Точка сборки приложения: здесь создаются все объекты и связываются слои.
 * Сервисы получают зависимости через конструктор и знают только интерфейсы репозиториев (DIP).
 */
public class AppContext {
    private final EventBus events;
    private final StoreService storeService;
    private final AuthService authService;
    private final OrderService orderService;
    private final StatsService statsService;
    private final LowStockMonitor lowStockMonitor;

    public AppContext() {
        DatabaseConfig db = DatabaseConfig.getInstance();
        ProductRepository products = new ProductRepositoryImpl(db);
        UserRepository users = new UserRepositoryImpl(db);
        OrderRepository orders = new OrderRepositoryImpl(db);

        events = new EventBus();
        storeService = new StoreService("Wardrop", products, events);
        authService = new AuthService(users, new Sha256PasswordEncoder(), events);
        orderService = new OrderService(orders, storeService, events);
        statsService = new StatsService(storeService, orderService, authService);
        lowStockMonitor = new LowStockMonitor(storeService, events, StatsService.LOW_STOCK_THRESHOLD, 15);
    }

    public EventBus getEvents() {
        return events;
    }

    public StoreService getStoreService() {
        return storeService;
    }

    public AuthService getAuthService() {
        return authService;
    }

    public OrderService getOrderService() {
        return orderService;
    }

    public StatsService getStatsService() {
        return statsService;
    }

    public LowStockMonitor getLowStockMonitor() {
        return lowStockMonitor;
    }
}
