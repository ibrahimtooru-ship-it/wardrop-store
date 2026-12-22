package kz.wardrop.application.service;

import kz.wardrop.application.event.EventBus;
import kz.wardrop.application.event.StoreEventType;
import kz.wardrop.domain.entity.Cart;
import kz.wardrop.domain.entity.CartItem;
import kz.wardrop.domain.entity.Customer;
import kz.wardrop.domain.entity.Order;
import kz.wardrop.domain.entity.OrderStatus;
import kz.wardrop.domain.entity.Payment;
import kz.wardrop.domain.entity.PaymentMethod;
import kz.wardrop.domain.entity.Product;
import kz.wardrop.domain.exception.OutOfStockException;
import kz.wardrop.domain.exception.StoreException;
import kz.wardrop.domain.repository.OrderRepository;

import java.util.ArrayList;
import java.util.List;

/** Оформление, оплата и отмена заказов (из первого проекта). */
public class OrderService {
    private static final String PHONE_REGEX = "\\+?\\d{10,15}";

    private final OrderRepository repository;
    private final StoreService store;
    private final EventBus events;

    public OrderService(OrderRepository repository, StoreService store, EventBus events) {
        this.repository = repository;
        this.store = store;
        this.events = events;
    }

    public Order placeOrder(Customer customer, String address, String phone) throws StoreException {
        Cart cart = customer.getCart();
        if (cart.isEmpty()) {
            throw new StoreException("Корзина пуста.");
        }
        if (address == null || address.trim().length() < 5) {
            throw new StoreException("Укажите адрес доставки (не короче 5 символов).");
        }
        if (phone == null || !phone.trim().matches(PHONE_REGEX)) {
            throw new StoreException("Телефон: от 10 до 15 цифр, можно с + в начале.");
        }
        // Сначала проверяем все позиции по актуальным остаткам (как в первом проекте)
        for (CartItem item : cart.getItems()) {
            Product actual = store.findProductById(item.getProduct().getId());
            if (item.getQuantity() > actual.getStock()) {
                throw new OutOfStockException(actual.getName(), actual.getStock());
            }
        }
        Order order = new Order(customer, new ArrayList<>(cart.getItems()), address.trim(), phone.trim());
        // Сохранение и списание остатков — одной транзакцией в базе
        repository.create(order);
        customer.getOrders().add(0, order);
        cart.clear();
        store.reload();
        events.publish(StoreEventType.ORDERS_CHANGED);
        events.publish(StoreEventType.PRODUCTS_CHANGED);
        return order;
    }

    public void payOrder(Order order, PaymentMethod method, String cardNumber) throws StoreException {
        if (order.getStatus() != OrderStatus.NEW) {
            throw new StoreException("Заказ №" + order.getId() + " нельзя оплатить (статус: "
                    + order.getStatus().getTitle() + ").");
        }
        // Зависимость: Payment нужен только внутри этого метода (локальная переменная)
        Payment payment = new Payment(order.getTotal(), method, cardNumber);
        payment.process();
        repository.savePayment(order, payment);
        order.markPaid(payment);
        events.publish(StoreEventType.ORDERS_CHANGED);
    }

    public void cancelOrder(Order order) throws StoreException {
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new StoreException("Заказ №" + order.getId() + " уже отменён.");
        }
        repository.cancel(order);
        order.cancel();
        store.reload();
        events.publish(StoreEventType.ORDERS_CHANGED);
        events.publish(StoreEventType.PRODUCTS_CHANGED);
    }

    public List<Order> loadOrders(Customer customer) throws StoreException {
        List<Order> orders = repository.findByCustomer(customer);
        customer.setOrders(orders);
        return orders;
    }

    public List<Order> getAllOrders() throws StoreException {
        return repository.findAll();
    }
}
