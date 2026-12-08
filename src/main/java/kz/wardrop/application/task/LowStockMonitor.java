package kz.wardrop.application.task;

import kz.wardrop.application.dto.LowStockReport;
import kz.wardrop.application.event.EventBus;
import kz.wardrop.application.event.StoreEvent;
import kz.wardrop.application.event.StoreEventType;
import kz.wardrop.application.service.StoreService;
import kz.wardrop.domain.entity.Product;
import kz.wardrop.domain.exception.DataAccessException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Фоновый монитор остатков (Runnable + Thread).
 * Каждые N секунд проверяет базу и сообщает, каких товаров осталось мало.
 */
public class LowStockMonitor implements Runnable {
    private final StoreService store;
    private final EventBus events;
    // Set: ID товаров, о которых уже предупредили, чтобы не повторять уведомление
    private final Set<Integer> alreadyReported = new HashSet<>();

    private final Object reportLock = new Object();
    private volatile int threshold;
    private volatile int intervalSeconds;
    private Thread thread;

    public LowStockMonitor(StoreService store, EventBus events, int threshold, int intervalSeconds) {
        this.store = store;
        this.events = events;
        this.threshold = threshold;
        this.intervalSeconds = intervalSeconds;
    }

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            checkNow();
            try {
                Thread.sleep(intervalSeconds * 1000L);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt(); // восстанавливаем флаг и выходим из цикла
            }
        }
    }

    /** Одна проверка остатков. */
    public void checkNow() {
        synchronized (reportLock) {
            check();
        }
    }

    private void check() {
        try {
            List<Product> low = store.findLowStock(threshold);
            List<Product> newlyLow = new ArrayList<>();
            Set<Integer> currentIds = new HashSet<>();
            for (Product product : low) {
                currentIds.add(product.getId());
                if (alreadyReported.add(product.getId())) {
                    newlyLow.add(product);
                }
            }
            // Товары, которые пополнили, снова могут попасть в уведомление в будущем
            alreadyReported.retainAll(currentIds);
            events.publish(new StoreEvent(StoreEventType.LOW_STOCK,
                    new LowStockReport(low, newlyLow, threshold, LocalDateTime.now())));
        } catch (DataAccessException e) {
            // база временно недоступна — попробуем на следующей проверке
        }
    }

    public synchronized void start() {
        if (isRunning()) {
            return;
        }
        thread = new Thread(this, "Монитор остатков");
        thread.setDaemon(true);
        thread.start();
    }

    public synchronized void stop() {
        if (thread != null) {
            thread.interrupt();
        }
    }

    public synchronized boolean isRunning() {
        return thread != null && thread.isAlive();
    }

    public String getThreadName() {
        return thread == null ? "Монитор остатков" : thread.getName();
    }

    public int getThreshold() {
        return threshold;
    }

    public void setThreshold(int threshold) {
        if (threshold < 0) {
            throw new IllegalArgumentException("Порог не может быть отрицательным.");
        }
        synchronized (reportLock) {
            this.threshold = threshold;
            alreadyReported.clear();
        }
    }

    public int getIntervalSeconds() {
        return intervalSeconds;
    }

    public void setIntervalSeconds(int intervalSeconds) {
        if (intervalSeconds < 1) {
            throw new IllegalArgumentException("Интервал должен быть не меньше 1 секунды.");
        }
        this.intervalSeconds = intervalSeconds;
    }
}
