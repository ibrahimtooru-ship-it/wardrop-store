package kz.wardrop.presentation.ui;

import kz.wardrop.domain.entity.Order;
import kz.wardrop.domain.exception.StoreException;
import kz.wardrop.presentation.controller.CustomerOrderController;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDateTime;

/** Мои заказы: состав, оплата и отмена (Pay / Cancel / My orders из первого проекта). */
public class MyOrdersPage extends JPanel {
    private final CustomerOrderController controller;
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"№", "Дата", "Статус", "Оплата", "Позиций", "Сумма"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int column) {
            return column == 0 || column == 4 ? Integer.class : column == 1 ? LocalDateTime.class
                    : column == 5 ? Double.class : String.class;
        }
    };
    private final JTable table = new JTable(model);
    private final JLabel countLabel = AppStyle.hint(" ");

    public MyOrdersPage(CustomerOrderController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(0, 12));
        setOpaque(false);

        AppStyle.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setMaxWidth(70);
        table.getColumnModel().getColumn(0).setCellRenderer(Renderers.centerRenderer());
        table.getColumnModel().getColumn(1).setCellRenderer(Renderers.dateRenderer());
        table.getColumnModel().getColumn(2).setCellRenderer(Renderers.statusRenderer());
        table.getColumnModel().getColumn(4).setCellRenderer(Renderers.centerRenderer());
        table.getColumnModel().getColumn(4).setMaxWidth(90);
        table.getColumnModel().getColumn(5).setCellRenderer(Renderers.moneyRenderer());
        JScrollPane scroll = new JScrollPane(table);
        AppStyle.styleScrollPane(scroll, 12);

        JButton details = AppStyle.button("Состав", "Товары в выбранном заказе");
        JButton pay = AppStyle.primaryButton("Оплатить", "Оплатить картой или наличными");
        JButton cancel = AppStyle.dangerButton("Отменить", "Отменить заказ, товары вернутся на склад");
        JButton refresh = AppStyle.button("Обновить", "Загрузить заказы из базы");
        details.addActionListener(e -> withSelected(o -> JOptionPane.showMessageDialog(this, controller.details(o),
                "Заказ №" + o.getId(), JOptionPane.PLAIN_MESSAGE)));
        pay.addActionListener(e -> withSelected(o -> {
            if (controller.pay(this, o)) {
                JOptionPane.showMessageDialog(this, "Заказ №" + o.getId() + " оплачен: " + o.getPayment() + ".",
                        "Оплата", JOptionPane.INFORMATION_MESSAGE);
            }
        }));
        cancel.addActionListener(e -> withSelected(o -> {
            if (JOptionPane.showConfirmDialog(this, "Отменить заказ №" + o.getId() + "?\nТовары вернутся на склад.",
                    "Отмена заказа", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION) {
                controller.cancel(o);
            }
        }));
        refresh.addActionListener(e -> {
            try {
                controller.reload();
                refresh();
            } catch (StoreException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        toolbar.setOpaque(false);
        toolbar.add(details);
        toolbar.add(pay);
        toolbar.add(cancel);
        toolbar.add(refresh);

        add(toolbar, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(countLabel, BorderLayout.SOUTH);
    }

    @FunctionalInterface
    private interface OrderAction {
        void run(Order order) throws StoreException;
    }

    private void withSelected(OrderAction action) {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Сначала выберите заказ в таблице.", "Мои заказы",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        try {
            action.run(controller.find((Integer) model.getValueAt(table.convertRowIndexToModel(row), 0)));
        } catch (StoreException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Ошибка", JOptionPane.WARNING_MESSAGE);
        }
    }

    public void refresh() {
        Integer selected = table.getSelectedRow() < 0 ? null : (Integer) table.getValueAt(table.getSelectedRow(), 0);
        model.setRowCount(0);
        for (Order o : controller.getOrders()) {
            model.addRow(new Object[]{o.getId(), o.getDetails().getCreatedAt(), o.getStatus().getTitle(),
                    o.getPayment() == null ? "—" : o.getPayment().toString(), o.getItems().size(), o.getTotal()});
        }
        countLabel.setText("Заказов: " + model.getRowCount());
        if (selected != null) {
            for (int r = 0; r < table.getRowCount(); r++) {
                if (selected.equals(table.getValueAt(r, 0))) {
                    table.setRowSelectionInterval(r, r);
                }
            }
        }
    }

    public JTable getTable() {
        return table;
    }
}
