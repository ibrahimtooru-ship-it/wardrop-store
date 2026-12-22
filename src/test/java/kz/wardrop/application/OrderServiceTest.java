package kz.wardrop.application;

import kz.wardrop.application.event.EventBus;
import kz.wardrop.application.service.OrderService;
import kz.wardrop.application.service.StoreService;
import kz.wardrop.domain.entity.Customer;
import kz.wardrop.domain.entity.Order;
import kz.wardrop.domain.entity.OrderStatus;
import kz.wardrop.domain.entity.PaymentMethod;
import kz.wardrop.domain.exception.StoreException;
import kz.wardrop.fake.InMemoryOrderRepository;
import kz.wardrop.fake.InMemoryProductRepository;
import kz.wardrop.fake.TestData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("OrderService: оформление, оплата и отмена заказа")
class OrderServiceTest {
    private StoreService store;
    private OrderService orders;
    private Customer customer;

    @BeforeEach
    void setUp() throws StoreException {
        InMemoryProductRepository products = new InMemoryProductRepository();
        TestData.fill(products);
        EventBus events = new EventBus();
        store = new StoreService("Wardrop", products, events);
        store.reload();
        orders = new OrderService(new InMemoryOrderRepository(products), store, events);
        customer = new Customer(2, "aigerim", "hash", "salt", "Айгерим Сапарова");
    }

    @Test
    @DisplayName("заказ списывает остаток, очищает корзину и попадает в «Мои заказы»")
    void placeOrder() throws StoreException {
        customer.getCart().addItem(store.findProductById(6), 3);
        Order order = orders.placeOrder(customer, "Алматы, Абая 52", "+77011112233");
        assertEquals(1, store.findProductById(6).getStock());
        assertTrue(customer.getCart().isEmpty());
        assertEquals(order, customer.getOrders().get(0));
        assertEquals(29990 * 3 * 0.95, order.getTotal(), 0.001);
    }

    @Test
    @DisplayName("проверка данных: пустая корзина, адрес, телефон")
    void validation() throws StoreException {
        assertThrows(StoreException.class, () -> orders.placeOrder(customer, "Алматы, Абая 52", "+77011112233"));
        customer.getCart().addItem(store.findProductById(1), 1);
        assertThrows(StoreException.class, () -> orders.placeOrder(customer, "Ал", "+77011112233"));
        assertThrows(StoreException.class, () -> orders.placeOrder(customer, "Алматы, Абая 52", "12345"));
    }

    @Test
    @DisplayName("оплата: только для нового заказа, второй раз нельзя")
    void pay() throws StoreException {
        customer.getCart().addItem(store.findProductById(1), 1);
        Order order = orders.placeOrder(customer, "Алматы, Абая 52", "+77011112233");
        orders.payOrder(order, PaymentMethod.CARD, "4111111111111111");
        assertEquals(OrderStatus.PAID, order.getStatus());
        assertThrows(StoreException.class, () -> orders.payOrder(order, PaymentMethod.CASH, null));
    }

    @Test
    @DisplayName("отмена возвращает товар на склад")
    void cancel() throws StoreException {
        customer.getCart().addItem(store.findProductById(8), 3);
        Order order = orders.placeOrder(customer, "Алматы, Абая 52", "+77011112233");
        assertEquals(0, store.findProductById(8).getStock());
        orders.cancelOrder(order);
        assertEquals(3, store.findProductById(8).getStock());
        assertEquals(OrderStatus.CANCELLED, order.getStatus());
    }
}
