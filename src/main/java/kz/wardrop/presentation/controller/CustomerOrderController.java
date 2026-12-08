package kz.wardrop.presentation.controller;

import kz.wardrop.application.service.OrderService;
import kz.wardrop.domain.entity.Customer;
import kz.wardrop.domain.entity.Order;
import kz.wardrop.domain.entity.OrderStatus;
import kz.wardrop.domain.entity.PaymentMethod;
import kz.wardrop.domain.exception.StoreException;
import kz.wardrop.presentation.ui.FormDialog;
import kz.wardrop.presentation.ui.Renderers;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTextField;
import java.awt.Component;
import java.util.List;

/** Покупатель: мои заказы, оплата и отмена (пункты 5–7 меню первого проекта). */
public class CustomerOrderController {
    private final OrderService orders;
    private final Customer customer;

    public CustomerOrderController(OrderService orders, Customer customer) {
        this.orders = orders;
        this.customer = customer;
    }

    public List<Order> getOrders() {
        return customer.getOrders();
    }

    public void reload() throws StoreException {
        orders.loadOrders(customer);
    }

    public Order find(int id) throws StoreException {
        for (Order order : customer.getOrders()) {
            if (order.getId() == id) {
                return order;
            }
        }
        throw new StoreException("Заказ №" + id + " не найден.");
    }

    /** Форма оплаты: способ (карта/наличные) и номер карты. */
    public boolean pay(Component parent, Order order) throws StoreException {
        if (order.getStatus() != OrderStatus.NEW) {
            throw new StoreException("Заказ №" + order.getId() + " нельзя оплатить (статус: "
                    + order.getStatus().getTitle() + ").");
        }
        JComboBox<PaymentMethod> method = new JComboBox<>(PaymentMethod.values());
        JTextField card = new JTextField();
        method.addActionListener(e -> card.setEnabled(method.getSelectedItem() == PaymentMethod.CARD));

        FormDialog form = new FormDialog();
        form.addField("Заказ", new JLabel("№" + order.getId()));
        form.addField("К оплате", new JLabel(Renderers.money(order.getTotal())));
        form.addField("Способ оплаты", method);
        form.addField("Номер карты", card);
        form.addHint("16 цифр. Сохраняются только последние 4 цифры.");
        boolean ok = form.show(parent, "Оплата заказа", () -> {
            if (method.getSelectedItem() == PaymentMethod.CARD
                    && !card.getText().replace(" ", "").matches("\\d{16}")) {
                return "Номер карты должен содержать 16 цифр.";
            }
            return null;
        });
        if (!ok) {
            return false;
        }
        orders.payOrder(order, (PaymentMethod) method.getSelectedItem(), card.getText());
        return true;
    }

    public void cancel(Order order) throws StoreException {
        orders.cancelOrder(order);
    }

    public String details(Order order) {
        return OrderView.html(order);
    }
}
