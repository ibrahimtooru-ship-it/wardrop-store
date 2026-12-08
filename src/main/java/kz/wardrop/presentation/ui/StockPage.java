package kz.wardrop.presentation.ui;

import kz.wardrop.application.dto.LowStockReport;
import kz.wardrop.application.task.LowStockMonitor;
import kz.wardrop.domain.entity.Product;
import kz.wardrop.presentation.controller.ProductController;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.Timer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.format.DateTimeFormatter;

/** Склад: управление фоновым потоком «Монитор остатков» и список товаров, которых мало. */
public class StockPage extends JPanel {
    private final LowStockMonitor monitor;
    private final ProductController products;
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Название", "Тип", "Размер", "Остаток"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int column) {
            return column == 0 || column == 4 ? Integer.class : String.class;
        }
    };
    private final JTable table = new JTable(model);
    private final JLabel stateLabel = AppStyle.label(" ", AppStyle.font(Font.BOLD, 16f), AppStyle.TEXT);
    private final JLabel threadLabel = AppStyle.hint(" ");
    private final JLabel lastCheckLabel = AppStyle.hint("Проверок ещё не было");
    private final JSpinner thresholdSpinner = new JSpinner(new SpinnerNumberModel(5, 0, 100, 1));
    private final JSpinner intervalSpinner = new JSpinner(new SpinnerNumberModel(15, 1, 600, 1));

    public StockPage(LowStockMonitor monitor, ProductController products) {
        this.monitor = monitor;
        this.products = products;
        setLayout(new BorderLayout(0, 14));
        setOpaque(false);
        thresholdSpinner.setValue(monitor.getThreshold());
        intervalSpinner.setValue(monitor.getIntervalSeconds());
        AppStyle.styleSpinner(thresholdSpinner);
        AppStyle.styleSpinner(intervalSpinner);

        JButton start = AppStyle.primaryButton("Запустить", "Запустить поток монитора");
        JButton stop = AppStyle.dangerButton("Остановить", "Остановить поток (interrupt)");
        JButton checkNow = AppStyle.button("Проверить сейчас", "Одна проверка без ожидания");
        start.addActionListener(e -> {
            applySettings();
            monitor.start();
            updateState();
        });
        stop.addActionListener(e -> monitor.stop());
        checkNow.addActionListener(e -> {
            applySettings();
            new Thread(monitor::checkNow, "Разовая проверка остатков").start();
        });

        JPanel settings = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        settings.setOpaque(false);
        settings.add(AppStyle.fieldLabel("Порог, шт."));
        settings.add(thresholdSpinner);
        settings.add(AppStyle.fieldLabel("Интервал, сек"));
        settings.add(intervalSpinner);
        settings.add(start);
        settings.add(stop);
        settings.add(checkNow);

        JPanel info = new JPanel(new GridLayout(3, 1, 0, 4));
        info.setOpaque(false);
        info.add(stateLabel);
        info.add(threadLabel);
        info.add(lastCheckLabel);

        JPanel monitorCard = AppStyle.card(14);
        monitorCard.setLayout(new BorderLayout(0, 12));
        monitorCard.add(info, BorderLayout.NORTH);
        monitorCard.add(settings, BorderLayout.CENTER);

        AppStyle.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(60);
        table.getColumnModel().getColumn(0).setCellRenderer(Renderers.centerRenderer());
        table.getColumnModel().getColumn(3).setCellRenderer(Renderers.centerRenderer());
        table.getColumnModel().getColumn(4).setCellRenderer(Renderers.stockRenderer(Integer.MAX_VALUE));
        JScrollPane scroll = new JScrollPane(table);
        AppStyle.styleScrollPane(scroll, 12);

        JButton restock = AppStyle.primaryButton("Пополнить", "Пополнить выбранный товар");
        restock.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Выберите товар в списке.", "Склад", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            products.restock((Integer) model.getValueAt(row, 0));
        });
        JPanel listHeader = new JPanel(new BorderLayout());
        listHeader.setOpaque(false);
        listHeader.add(AppStyle.heading("Мало на складе"), BorderLayout.WEST);
        listHeader.add(restock, BorderLayout.EAST);

        JPanel list = new JPanel(new BorderLayout(0, 10));
        list.setOpaque(false);
        list.add(listHeader, BorderLayout.NORTH);
        list.add(scroll, BorderLayout.CENTER);

        add(monitorCard, BorderLayout.NORTH);
        add(list, BorderLayout.CENTER);

        // Таймер интерфейса раз в секунду показывает, жив ли поток (isAlive)
        new Timer(1000, e -> updateState()).start();
        updateState();
    }

    private void applySettings() {
        monitor.setThreshold((Integer) thresholdSpinner.getValue());
        monitor.setIntervalSeconds((Integer) intervalSpinner.getValue());
    }

    public void updateState() {
        boolean alive = monitor.isRunning();
        stateLabel.setText(alive ? "● Монитор работает" : "○ Монитор остановлен");
        stateLabel.setForeground(alive ? AppStyle.SUCCESS : AppStyle.DANGER);
        threadLabel.setText("Поток «" + monitor.getThreadName() + "», isAlive() = " + alive
                + ". Проверка каждые " + monitor.getIntervalSeconds() + " с, порог ≤ " + monitor.getThreshold() + " шт.");
    }

    /** Вызывается из Dashboard (Observer) после каждой проверки фонового потока. */
    public void update(LowStockReport report) {
        model.setRowCount(0);
        for (Product p : report.getLowStock()) {
            model.addRow(new Object[]{p.getId(), p.getName(), p.getCategory(), p.getSize(), p.getStock()});
        }
        lastCheckLabel.setText("Последняя проверка: " + report.getCheckedAt().format(DateTimeFormatter.ofPattern("HH:mm:ss"))
                + " · найдено товаров: " + report.getLowStock().size());
        updateState();
    }

    public JTable getTable() {
        return table;
    }
}
