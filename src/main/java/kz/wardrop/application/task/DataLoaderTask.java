package kz.wardrop.application.task;

import kz.wardrop.application.event.EventBus;
import kz.wardrop.application.event.StoreEvent;
import kz.wardrop.application.event.StoreEventType;
import kz.wardrop.application.service.OrderService;
import kz.wardrop.application.service.StoreService;
import kz.wardrop.domain.entity.Customer;
import kz.wardrop.domain.exception.StoreException;

/**
 * Фоновая загрузка данных (Runnable). Запускается в отдельном потоке после входа,
 * чтобы окно не зависало, пока идут запросы к базе.
 */
public class DataLoaderTask implements Runnable {
    private final StoreService store;
    private final OrderService orders;
    private final Customer customer;
    private final EventBus events;

    public DataLoaderTask(StoreService store, OrderService orders, Customer customer, EventBus events) {
        this.store = store;
        this.orders = orders;
        this.customer = customer;
        this.events = events;
    }

    @Override
    public void run() {
        try {
            store.reload();
            if (customer != null) {
                orders.loadOrders(customer);
            }
            events.publish(new StoreEvent(StoreEventType.DATA_LOADED, null));
        } catch (StoreException e) {
            events.publish(new StoreEvent(StoreEventType.DATA_LOADED, e));
        }
    }

    /** Создаёт и запускает поток с понятным именем. */
    public static Thread start(DataLoaderTask task) {
        Thread thread = new Thread(task, "Загрузка данных");
        thread.setDaemon(true);
        thread.start();
        return thread;
    }
}
