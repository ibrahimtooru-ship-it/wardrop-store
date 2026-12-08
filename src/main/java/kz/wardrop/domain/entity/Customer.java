package kz.wardrop.domain.entity;

import java.util.ArrayList;
import java.util.List;

/** Покупатель (из первого проекта). */
public class Customer extends User {
    public static final double DISCOUNT = 0.05;

    // Композиция: корзина создаётся вместе с покупателем и без него не существует
    private final Cart cart = new Cart();
    // Ассоциация: покупатель связан со своими заказами
    private final List<Order> orders = new ArrayList<>();

    public Customer(int id, String username, String passwordHash, String salt, String fullName) {
        super(id, username, passwordHash, salt, fullName);
    }

    public Cart getCart() {
        return cart;
    }

    public List<Order> getOrders() {
        return orders;
    }

    public void setOrders(List<Order> loaded) {
        orders.clear();
        orders.addAll(loaded);
    }

    @Override
    public String getRole() {
        return "CUSTOMER";
    }

    @Override
    public String getRoleTitle() {
        return "Покупатель";
    }

    @Override
    public double getDiscountRate() {
        return DISCOUNT; // скидка 5% зарегистрированным покупателям
    }
}
