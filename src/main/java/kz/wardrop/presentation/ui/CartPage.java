package kz.wardrop.presentation.ui;

import kz.wardrop.domain.entity.Cart;
import kz.wardrop.domain.entity.CartItem;
import kz.wardrop.domain.entity.Order;
import kz.wardrop.domain.exception.StoreException;
import kz.wardrop.presentation.controller.ShopController;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

/** Корзина покупателя (View cart / Place order из первого проекта). */
public class CartPage extends JPanel {
    private final ShopController shop;
    private final Runnable onOrderPlaced;
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Товар", "Размер", "Цена", "Кол-во", "Сумма"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int column) {
            return column == 0 || column == 4 ? Integer.class : column == 3 || column == 5 ? Double.class : String.class;
        }
    };
    private final JTable table = new JTable(model);
    private final JLabel subtotalLabel = AppStyle.label(" ", AppStyle.bodyFont(), AppStyle.TEXT);
    private final JLabel discountLabel = AppStyle.label(" ", AppStyle.bodyFont(), AppStyle.SUCCESS);
    private final JLabel totalLabel = AppStyle.label(" ", AppStyle.font(Font.BOLD, 24f), AppStyle.TEXT);
    private final JButton checkout = AppStyle.primaryButton("Оформить заказ", "Указать адрес и телефон доставки");

    public CartPage(ShopController shop, Runnable onOrderPlaced) {
        this.shop = shop;
        this.onOrderPlaced = onOrderPlaced;
        setLayout(new BorderLayout(16, 12));
        setOpaque(false);

        AppStyle.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setMaxWidth(60);
        table.getColumnModel().getColumn(0).setCellRenderer(Renderers.centerRenderer());
        table.getColumnModel().getColumn(2).setCellRenderer(Renderers.centerRenderer());
        table.getColumnModel().getColumn(3).setCellRenderer(Renderers.moneyRenderer());
        table.getColumnModel().getColumn(4).setCellRenderer(Renderers.centerRenderer());
        table.getColumnModel().getColumn(5).setCellRenderer(Renderers.moneyRenderer());
        JScrollPane scroll = new JScrollPane(table);
        AppStyle.styleScrollPane(scroll, 12);

        JButton change = AppStyle.button("Изменить кол-во", "Изменить количество выбранной позиции");
        JButton remove = AppStyle.dangerButton("Удалить", "Убрать позицию из корзины");
        JButton clear = AppStyle.button("Очистить", "Убрать всё из корзины");
        change.addActionListener(e -> changeQuantity());
        remove.addActionListener(e -> removeSelected());
        clear.addActionListener(e -> {
            if (!shop.getCustomer().getCart().isEmpty() && JOptionPane.showConfirmDialog(this, "Очистить корзину?",
                    "Корзина", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                shop.clearCart();
            }
        });
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        toolbar.setOpaque(false);
        toolbar.add(change);
        toolbar.add(remove);
        toolbar.add(clear);

        JPanel left = new JPanel(new BorderLayout(0, 12));
        left.setOpaque(false);
        left.add(toolbar, BorderLayout.NORTH);
        left.add(scroll, BorderLayout.CENTER);

        add(left, BorderLayout.CENTER);
        add(createSummary(), BorderLayout.EAST);
        checkout.addActionListener(e -> doCheckout());
        refresh();
    }

    private JPanel createSummary() {
        JPanel card = AppStyle.card(16);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(280, 0));
        checkout.setMaximumSize(new Dimension(Integer.MAX_VALUE, AppStyle.BUTTON_HEIGHT + 4));
        JComponent[] items = {AppStyle.caption("Итог заказа"), subtotalLabel, discountLabel, totalLabel, checkout,
                AppStyle.hint("<html><body style='width:220px'>Скидка 5% для зарегистрированных покупателей "
                        + "(getDiscountRate() класса Customer).</body></html>")};
        int[] gaps = {12, 6, 10, 18, 12, 0};
        for (int i = 0; i < items.length; i++) {
            items[i].setAlignmentX(Component.LEFT_ALIGNMENT);
            card.add(items[i]);
            card.add(Box.createVerticalStrut(gaps[i]));
        }
        card.add(Box.createVerticalGlue());
        return card;
    }

    public void refresh() {
        Cart cart = shop.getCustomer().getCart();
        model.setRowCount(0);
        for (CartItem item : cart.getItems()) {
            model.addRow(new Object[]{item.getProduct().getId(), item.getProduct().getName(),
                    item.getProduct().getSize(), item.getPrice(), item.getQuantity(), item.getTotal()});
        }
        double subtotal = cart.getTotal();
        double rate = shop.getCustomer().getDiscountRate();
        subtotalLabel.setText("Подытог: " + Renderers.money(subtotal));
        discountLabel.setText("Скидка " + Math.round(rate * 100) + "%: −" + Renderers.money(subtotal * rate));
        totalLabel.setText("Итого: " + Renderers.money(subtotal * (1 - rate)));
        checkout.setEnabled(!cart.isEmpty());
    }

    private Integer selectedId() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Сначала выберите позицию в корзине.", "Корзина",
                    JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        return (Integer) model.getValueAt(table.convertRowIndexToModel(row), 0);
    }

    private void changeQuantity() {
        Integer id = selectedId();
        if (id == null) {
            return;
        }
        Object current = model.getValueAt(table.convertRowIndexToModel(table.getSelectedRow()), 4);
        Object input = JOptionPane.showInputDialog(this, "Новое количество:", "Количество",
                JOptionPane.PLAIN_MESSAGE, null, null, current);
        if (input == null) {
            return;
        }
        try {
            shop.changeQuantity(id, Integer.parseInt(input.toString().trim()));
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Введите целое число.", "Проверьте данные", JOptionPane.WARNING_MESSAGE);
        } catch (StoreException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Проверьте данные", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void removeSelected() {
        Integer id = selectedId();
        if (id != null) {
            shop.removeFromCart(id);
        }
    }

    private void doCheckout() {
        try {
            Order order = shop.checkout(this);
            if (order != null) {
                JOptionPane.showMessageDialog(this, "Заказ №" + order.getId() + " оформлен на сумму "
                                + Renderers.money(order.getTotal()) + ".\nОплатить его можно во вкладке «Мои заказы».",
                        "Заказ оформлен", JOptionPane.INFORMATION_MESSAGE);
                onOrderPlaced.run();
            }
        } catch (StoreException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Заказ не оформлен", JOptionPane.WARNING_MESSAGE);
        }
    }

    public JTable getTable() {
        return table;
    }
}
