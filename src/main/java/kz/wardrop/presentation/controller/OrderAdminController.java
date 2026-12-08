package kz.wardrop.presentation.controller;

import kz.wardrop.application.service.OrderService;
import kz.wardrop.domain.entity.Order;
import kz.wardrop.domain.exception.StoreException;
import kz.wardrop.presentation.ui.Renderers;

import javax.swing.JOptionPane;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Админ: все заказы, состав и отмена (как «View all orders» в первом проекте). */
public class OrderAdminController extends Controller<Order> {
    private final OrderService orders;
    // Map: последние загруженные заказы по номеру для быстрого доступа
    private final Map<Integer, Order> byId = new HashMap<>();

    public OrderAdminController(OrderService orders) {
        this.orders = orders;
    }

    @Override
    protected String[] getColumns() {
        return new String[]{"№", "Покупатель", "Дата", "Статус", "Оплата", "Сумма"};
    }

    @Override
    protected Class<?>[] getColumnTypes() {
        return new Class<?>[]{Integer.class, String.class, LocalDateTime.class, String.class, String.class, Double.class};
    }

    @Override
    protected Object[] toRow(Order o) {
        return new Object[]{o.getId(), o.getCustomer().getFullName(), o.getDetails().getCreatedAt(),
                o.getStatus().getTitle(), o.getPayment() == null ? "—" : o.getPayment().toString(), o.getTotal()};
    }

    @Override
    protected List<Order> fetchAll() throws StoreException {
        List<Order> list = orders.getAllOrders();
        byId.clear();
        for (Order order : list) {
            byId.put(order.getId(), order);
        }
        return list;
    }

    @Override
    protected Order findById(int id) throws StoreException {
        Order order = byId.get(id);
        if (order == null) {
            throw new StoreException("Заказ не найден. Нажмите Refresh.");
        }
        return order;
    }

    @Override
    public boolean canAdd() {
        return false;
    }

    @Override
    public boolean canEdit() {
        return false;
    }

    @Override
    public boolean canDelete() {
        return false;
    }

    public void showDetails() {
        Integer id = selectedId();
        if (id != null) {
            run(() -> JOptionPane.showMessageDialog(table, OrderView.html(findById(id)),
                    "Заказ №" + id, JOptionPane.PLAIN_MESSAGE));
        }
    }

    public void cancelSelected() {
        Integer id = selectedId();
        if (id == null) {
            return;
        }
        run(() -> {
            Order order = findById(id);
            int answer = JOptionPane.showConfirmDialog(table, "Отменить заказ №" + id + " покупателя "
                            + order.getCustomer().getFullName() + "?\nТовары вернутся на склад.",
                    "Отмена заказа", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (answer == JOptionPane.YES_OPTION) {
                orders.cancelOrder(order);
                dataChanged();
            }
        });
    }

    static String money(double value) {
        return Renderers.money(value);
    }
}
