package kz.wardrop.presentation.controller;

import kz.wardrop.application.service.OrderService;
import kz.wardrop.application.service.StoreService;
import kz.wardrop.application.sort.SortStrategy;
import kz.wardrop.domain.entity.Customer;
import kz.wardrop.domain.entity.Order;
import kz.wardrop.domain.entity.Product;
import kz.wardrop.domain.entity.ProductType;
import kz.wardrop.domain.exception.StoreException;
import kz.wardrop.presentation.ui.FormDialog;
import kz.wardrop.presentation.ui.Renderers;

import javax.swing.JLabel;
import javax.swing.JTextField;
import java.awt.Component;
import java.util.List;

/** Покупатель: каталог и корзина (пункты 1–4 меню покупателя из первого проекта). */
public class ShopController {
    private final StoreService store;
    private final OrderService orders;
    private final Customer customer;

    public ShopController(StoreService store, OrderService orders, Customer customer) {
        this.store = store;
        this.orders = orders;
        this.customer = customer;
    }

    public Customer getCustomer() {
        return customer;
    }

    public List<Product> search(String text, ProductType type, String size, boolean onlyAvailable) {
        return store.search(text, type, size, onlyAvailable);
    }

    public void setSortStrategy(SortStrategy strategy) {
        store.setSortStrategy(strategy);
    }

    public List<ProductType> getCategories() {
        return store.getCategories();
    }

    public List<String> getSizes() {
        return store.getSizes();
    }

    public Product view(int productId) throws StoreException {
        Product product = store.findProductById(productId);
        store.viewProduct(product);
        return product;
    }

    public List<Product> getRecentlyViewed() {
        return store.getRecentlyViewed();
    }

    public void addToCart(int productId, int quantity) throws StoreException {
        customer.getCart().addItem(store.findProductById(productId), quantity);
    }

    public void changeQuantity(int productId, int quantity) throws StoreException {
        customer.getCart().updateQuantity(productId, quantity);
    }

    public void removeFromCart(int productId) {
        customer.getCart().removeItem(productId);
    }

    public void clearCart() {
        customer.getCart().clear();
    }

    /** Оформление заказа: форма адреса и телефона, затем OrderService.placeOrder. */
    public Order checkout(Component parent) throws StoreException {
        if (customer.getCart().isEmpty()) {
            throw new StoreException("Корзина пуста.");
        }
        JTextField address = new JTextField();
        JTextField phone = new JTextField();
        double subtotal = customer.getCart().getTotal();
        double total = subtotal * (1 - customer.getDiscountRate());

        FormDialog form = new FormDialog();
        form.addField("Покупатель", new JLabel(customer.getFullName()));
        form.addField("Адрес доставки *", address);
        form.addField("Телефон *", phone);
        form.addField("Сумма", new JLabel(Renderers.money(subtotal) + "  −5%  =  " + Renderers.money(total)));
        form.addHint("После оформления заказ можно оплатить во вкладке «Мои заказы».");
        boolean ok = form.show(parent, "Оформление заказа", () -> {
            if (address.getText().trim().length() < 5) {
                return "Укажите адрес доставки (не короче 5 символов).";
            }
            if (!phone.getText().trim().matches("\\+?\\d{10,15}")) {
                return "Телефон: от 10 до 15 цифр, можно с + в начале. Пример: +77011234567";
            }
            return null;
        });
        if (!ok) {
            return null;
        }
        return orders.placeOrder(customer, address.getText(), phone.getText());
    }
}
