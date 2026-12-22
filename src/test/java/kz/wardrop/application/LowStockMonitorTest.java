package kz.wardrop.application;

import kz.wardrop.application.dto.LowStockReport;
import kz.wardrop.application.event.EventBus;
import kz.wardrop.application.event.StoreEventType;
import kz.wardrop.application.service.StoreService;
import kz.wardrop.application.task.LowStockMonitor;
import kz.wardrop.domain.exception.StoreException;
import kz.wardrop.fake.InMemoryProductRepository;
import kz.wardrop.fake.TestData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Многопоточность: поток «Монитор остатков»")
class LowStockMonitorTest {
    private StoreService store;
    private EventBus events;

    @BeforeEach
    void setUp() throws StoreException {
        InMemoryProductRepository products = new InMemoryProductRepository();
        TestData.fill(products);
        events = new EventBus();
        store = new StoreService("Wardrop", products, events);
        store.reload();
    }

    @Test
    @Timeout(5)
    @DisplayName("поток запускается, находит товары с малым остатком и останавливается")
    void threadLifecycle() throws InterruptedException {
        CountDownLatch checked = new CountDownLatch(1);
        AtomicReference<LowStockReport> report = new AtomicReference<>();
        AtomicReference<String> threadName = new AtomicReference<>();
        events.subscribe(e -> {
            if (e.getType() == StoreEventType.LOW_STOCK) {
                report.set((LowStockReport) e.getData());
                threadName.set(Thread.currentThread().getName());
                checked.countDown();
            }
        });
        LowStockMonitor monitor = new LowStockMonitor(store, events, 5, 1);
        monitor.start();
        assertTrue(monitor.isRunning());
        assertTrue(checked.await(3, TimeUnit.SECONDS));
        // Проверка выполнялась не в главном потоке теста
        assertEquals("Монитор остатков", threadName.get());
        assertNotEquals(Thread.currentThread().getName(), threadName.get());
        assertEquals(2, report.get().getLowStock().size());
        monitor.stop();
        for (int i = 0; i < 50 && monitor.isRunning(); i++) {
            Thread.sleep(20);
        }
        assertFalse(monitor.isRunning());
    }

    @Test
    @DisplayName("Set alreadyReported: о товаре сообщается как о новом только один раз")
    void reportsOnlyOnce() {
        AtomicReference<LowStockReport> report = new AtomicReference<>();
        events.subscribe(e -> report.set((LowStockReport) e.getData()));
        LowStockMonitor monitor = new LowStockMonitor(store, events, 5, 60);
        monitor.checkNow();
        assertEquals(2, report.get().getNewlyLow().size());
        monitor.checkNow();
        assertEquals(0, report.get().getNewlyLow().size());
        assertEquals(2, report.get().getLowStock().size());
    }
}
