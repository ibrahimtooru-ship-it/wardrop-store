package kz.wardrop.fake;

import kz.wardrop.domain.entity.CartItem;
import kz.wardrop.domain.entity.Customer;
import kz.wardrop.domain.entity.Order;
import kz.wardrop.domain.entity.Payment;
import kz.wardrop.domain.exception.OutOfStockException;
import kz.wardrop.domain.repository.OrderRepository;

import java.util.ArrayList;
import java.util.List;

/** Хранилище заказов в памяти: повторяет логику транзакций JDBC-версии. */
public class InMemoryOrderRepository implements OrderRepository {
    private final List<Order> orders = new ArrayList<>();
    private final InMemoryProductRepository products;
    private int nextId = 1;

    public InMemoryOrderRepository(InMemoryProductRepository products) {
        this.products = products;
    }

    @Override
    public List<Order> findAll() {
        return new ArrayList<>(orders);
    }

    @Override
    public List<Order> findByCustomer(Customer customer) {
        List<Order> result = new ArrayList<>();
        for (Order order : orders) {
            if (order.getCustomer().getUsername().equals(customer.getUsername())) {
                result.add(order);
            }
        }
        return result;
    }

    @Override
    public int create(Order order) throws OutOfStockException {
        for (CartItem item : order.getItems()) {
            products.findById(item.getProduct().getId()).reduceStock(item.getQuantity());
        }
        order.setId(nextId++);
        orders.add(order);
        return order.getId();
    }

    @Override
    public void savePayment(Order order, Payment payment) {
        // В JDBC-версии здесь UPDATE orders + INSERT payments в одной транзакции
    }

    @Override
    public void cancel(Order order) {
        for (CartItem item : order.getItems()) {
            products.findById(item.getProduct().getId()).increaseStock(item.getQuantity());
        }
    }
}
