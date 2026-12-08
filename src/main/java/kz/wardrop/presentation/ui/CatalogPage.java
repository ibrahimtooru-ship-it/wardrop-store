package kz.wardrop.presentation.ui;

import kz.wardrop.application.service.StatsService;
import kz.wardrop.application.sort.SortByName;
import kz.wardrop.application.sort.SortByPrice;
import kz.wardrop.application.sort.SortByPriceDesc;
import kz.wardrop.application.sort.SortByStock;
import kz.wardrop.application.sort.SortStrategy;
import kz.wardrop.domain.entity.Product;
import kz.wardrop.domain.entity.ProductType;
import kz.wardrop.domain.exception.StoreException;
import kz.wardrop.presentation.controller.ShopController;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;

/** Каталог для покупателя: поиск, фильтры, сортировка, карточка товара и корзина. */
public class CatalogPage extends JPanel {
    private static final String ALL_TYPES = "Все типы";
    private static final String ALL_SIZES = "Все размеры";

    private final ShopController shop;
    private final JTextField search = AppStyle.searchField("Поиск по названию…");
    private final JComboBox<Object> typeBox = new JComboBox<>();
    private final JComboBox<String> sizeBox = new JComboBox<>();
    private final JComboBox<SortStrategy> sortBox = new JComboBox<>(new SortStrategy[]{
            new SortByName(), new SortByPrice(), new SortByPriceDesc(), new SortByStock()});
    private final JCheckBox onlyAvailable = new JCheckBox("Только в наличии", true);
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Название", "Тип", "Размер", "Особенность", "Цена", "Остаток"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int column) {
            return column == 0 || column == 6 ? Integer.class : column == 5 ? Double.class : String.class;
        }
    };
    private final JTable table = new JTable(model);
    private final JLabel countLabel = AppStyle.hint(" ");

    private final JLabel nameLabel = AppStyle.heading("Выберите товар");
    private final JLabel metaLabel = AppStyle.hint(" ");
    private final JLabel featureLabel = AppStyle.label(" ", AppStyle.bodyFont(), AppStyle.TEXT);
    private final JLabel careLabel = AppStyle.hint(" ");
    private final JLabel priceLabel = AppStyle.label(" ", AppStyle.font(Font.BOLD, 22f), AppStyle.TEXT);
    private final JSpinner quantity = new JSpinner(new SpinnerNumberModel(1, 1, 10, 1));
    private final JButton addButton = AppStyle.primaryButton("В корзину", "Добавить выбранный товар в корзину");
    private final JLabel feedback = AppStyle.hint(" ");
    private final JLabel recentLabel = AppStyle.hint(" ");
    private boolean updatingFilters;

    public CatalogPage(ShopController shop) {
        this.shop = shop;
        setLayout(new BorderLayout(16, 12));
        setOpaque(false);

        AppStyle.styleComboBox(typeBox);
        AppStyle.styleComboBox(sizeBox);
        AppStyle.styleComboBox(sortBox);
        AppStyle.styleCheckBox(onlyAvailable);
        AppStyle.styleSpinner(quantity);
        typeBox.setPreferredSize(new Dimension(150, AppStyle.BUTTON_HEIGHT));
        sizeBox.setPreferredSize(new Dimension(150, AppStyle.BUTTON_HEIGHT));
        sortBox.setPreferredSize(new Dimension(190, AppStyle.BUTTON_HEIGHT));
        search.setPreferredSize(new Dimension(230, AppStyle.BUTTON_HEIGHT));

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filters.setOpaque(false);
        filters.add(search);
        filters.add(typeBox);
        filters.add(sizeBox);
        filters.add(sortBox);
        filters.add(onlyAvailable);

        AppStyle.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setPreferredWidth(44);
        table.getColumnModel().getColumn(0).setMaxWidth(60);
        table.getColumnModel().getColumn(0).setCellRenderer(Renderers.centerRenderer());
        table.getColumnModel().getColumn(1).setPreferredWidth(170);
        table.getColumnModel().getColumn(2).setPreferredWidth(80);
        table.getColumnModel().getColumn(4).setPreferredWidth(190);
        table.getColumnModel().getColumn(3).setCellRenderer(Renderers.centerRenderer());
        table.getColumnModel().getColumn(3).setMaxWidth(70);
        table.getColumnModel().getColumn(5).setPreferredWidth(90);
        table.getColumnModel().getColumn(5).setCellRenderer(Renderers.moneyRenderer());
        table.getColumnModel().getColumn(6).setCellRenderer(Renderers.stockRenderer(StatsService.LOW_STOCK_THRESHOLD));
        table.getColumnModel().getColumn(6).setMaxWidth(90);
        JScrollPane scroll = new JScrollPane(table);
        AppStyle.styleScrollPane(scroll, 12);

        JPanel center = new JPanel(new BorderLayout(0, 8));
        center.setOpaque(false);
        center.add(scroll, BorderLayout.CENTER);
        center.add(countLabel, BorderLayout.SOUTH);

        add(filters, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
        add(createDetails(), BorderLayout.EAST);

        DocumentListener onSearch = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                refreshTable();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                refreshTable();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                refreshTable();
            }
        };
        search.getDocument().addDocumentListener(onSearch);
        typeBox.addActionListener(e -> refreshTable());
        sizeBox.addActionListener(e -> refreshTable());
        onlyAvailable.addActionListener(e -> refreshTable());
        sortBox.addActionListener(e -> {
            shop.setSortStrategy((SortStrategy) sortBox.getSelectedItem());
            refreshTable();
        });
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showSelected();
            }
        });
        addButton.addActionListener(e -> addToCart());
        showProduct(null);
    }

    private JPanel createDetails() {
        JPanel card = AppStyle.card(16);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(280, 0));

        JPanel buyRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buyRow.setOpaque(false);
        quantity.setPreferredSize(new Dimension(80, AppStyle.BUTTON_HEIGHT));
        buyRow.add(quantity);
        buyRow.add(addButton);

        JComponent[] items = {AppStyle.caption("Товар"), nameLabel, metaLabel, featureLabel, careLabel,
                priceLabel, buyRow, feedback, AppStyle.caption("Недавно просмотренные"), recentLabel};
        int[] gaps = {6, 2, 10, 4, 12, 10, 6, 22, 6, 0};
        for (int i = 0; i < items.length; i++) {
            items[i].setAlignmentX(Component.LEFT_ALIGNMENT);
            card.add(items[i]);
            card.add(Box.createVerticalStrut(gaps[i]));
        }
        card.add(Box.createVerticalGlue());
        return card;
    }

    /** Полное обновление: фильтры из Set-коллекций сервиса + таблица. */
    public void refresh() {
        updatingFilters = true;
        Object type = typeBox.getSelectedItem();
        Object size = sizeBox.getSelectedItem();
        typeBox.removeAllItems();
        typeBox.addItem(ALL_TYPES);
        for (ProductType t : shop.getCategories()) {
            typeBox.addItem(t);
        }
        sizeBox.removeAllItems();
        sizeBox.addItem(ALL_SIZES);
        for (String s : shop.getSizes()) {
            sizeBox.addItem(s);
        }
        typeBox.setSelectedItem(type == null ? ALL_TYPES : type);
        sizeBox.setSelectedItem(size == null ? ALL_SIZES : size);
        updatingFilters = false;
        refreshTable();
    }

    private void refreshTable() {
        if (updatingFilters) {
            return;
        }
        Integer selectedId = selectedId();
        Object type = typeBox.getSelectedItem();
        Object size = sizeBox.getSelectedItem();
        List<Product> products = shop.search(search.getText(),
                type instanceof ProductType ? (ProductType) type : null,
                size == null || ALL_SIZES.equals(size) ? null : size.toString(),
                onlyAvailable.isSelected());
        model.setRowCount(0);
        for (Product p : products) {
            model.addRow(new Object[]{p.getId(), p.getName(), p.getCategory(), p.getSize(), p.getFeature(),
                    p.getPrice(), p.getStock()});
        }
        countLabel.setText("Найдено товаров: " + products.size());
        if (selectedId != null) {
            for (int r = 0; r < table.getRowCount(); r++) {
                if (selectedId.equals(table.getValueAt(r, 0))) {
                    table.setRowSelectionInterval(r, r);
                }
            }
        }
        updateRecent();
    }

    private Integer selectedId() {
        int row = table.getSelectedRow();
        return row < 0 ? null : (Integer) table.getValueAt(row, 0);
    }

    private void showSelected() {
        Integer id = selectedId();
        if (id == null) {
            return;
        }
        try {
            showProduct(shop.view(id));
            feedback.setText(" ");
        } catch (StoreException e) {
            showProduct(null);
        }
        updateRecent();
    }

    /** Полиморфизм: getFeature() и getCareInstructions() у каждого типа свои. */
    private void showProduct(Product p) {
        addButton.setEnabled(p != null && p.getStock() > 0);
        quantity.setEnabled(p != null && p.getStock() > 0);
        if (p == null) {
            nameLabel.setText("Выберите товар");
            metaLabel.setText("Нажмите на строку в таблице");
            featureLabel.setText(" ");
            careLabel.setText(" ");
            priceLabel.setText(" ");
            return;
        }
        nameLabel.setText("<html><body style='width:225px'>" + p.getName() + "</body></html>");
        metaLabel.setText(p.getCategory() + " · размер " + p.getSize() + " · в наличии " + p.getStock() + " шт.");
        featureLabel.setText("Особенность: " + p.getFeature());
        careLabel.setText("<html><body style='width:225px'>Уход: " + p.getCareInstructions() + "</body></html>");
        priceLabel.setText(Renderers.money(p.getPrice()));
        ((SpinnerNumberModel) quantity.getModel()).setMaximum(Math.max(1, Math.min(10, p.getStock())));
        if ((Integer) quantity.getValue() > Math.max(1, p.getStock())) {
            quantity.setValue(1);
        }
    }

    private void updateRecent() {
        StringBuilder sb = new StringBuilder("<html><body style='width:225px'>");
        List<Product> recent = shop.getRecentlyViewed();
        if (recent.isEmpty()) {
            sb.append("пока пусто");
        }
        for (Product p : recent) {
            sb.append("• ").append(p.getName()).append(" — ").append(Renderers.money(p.getPrice())).append("<br>");
        }
        recentLabel.setText(sb.append("</body></html>").toString());
    }

    private void addToCart() {
        Integer id = selectedId();
        if (id == null) {
            return;
        }
        try {
            int qty = (Integer) quantity.getValue();
            shop.addToCart(id, qty);
            feedback.setForeground(AppStyle.SUCCESS);
            feedback.setText("✓ Добавлено в корзину: " + qty + " шт.");
        } catch (StoreException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Нельзя добавить", JOptionPane.WARNING_MESSAGE);
        }
    }

    public JTable getTable() {
        return table;
    }
}
