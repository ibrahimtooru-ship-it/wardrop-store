package kz.wardrop.domain.entity;

import kz.wardrop.domain.exception.StoreException;

import java.util.Collections;
import java.util.List;

/** Заказ (из первого проекта). */
public class Order {
    private int id;
    // Ассоциация: заказ знает, какой покупатель его сделал
    private final Customer customer;
    // Агрегация: заказ состоит из позиций, переданных ему из корзины
    private final List<CartItem> items;
    // Композиция: OrderDetails создаётся внутри заказа
    private final OrderDetails details;
    private final double discountRate;
    private Payment payment;
    private OrderStatus status;

    /** Новый заказ из корзины (как в первом проекте). */
    public Order(Customer customer, List<CartItem> items, String address, String phone) {
        this(0, customer, items, new OrderDetails(address, phone), OrderStatus.NEW, null, customer.getDiscountRate());
    }

    /** Заказ, загруженный из базы данных. */
    public Order(int id, Customer customer, List<CartItem> items, OrderDetails details,
                 OrderStatus status, Payment payment, double discountRate) {
        this.id = id;
        this.customer = customer;
        this.items = items;
        this.details = details;
        this.status = status;
        this.payment = payment;
        this.discountRate = discountRate;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public List<CartItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public OrderDetails getDetails() {
        return details;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public Payment getPayment() {
        return payment;
    }

    public double getDiscountRate() {
        return discountRate;
    }

    public double getSubtotal() {
        double subtotal = 0;
        for (CartItem item : items) {
            subtotal += item.getTotal();
        }
        return subtotal;
    }

    public double getTotal() {
        return getSubtotal() * (1 - discountRate);
    }

    public void markPaid(Payment payment) {
        this.payment = payment;
        this.status = OrderStatus.PAID;
    }

    public void cancel() throws StoreException {
        if (status == OrderStatus.CANCELLED) {
            throw new StoreException("Заказ №" + id + " уже отменён.");
        }
        status = OrderStatus.CANCELLED;
    }

    @Override
    public String toString() {
        return "Заказ №" + id;
    }
}
