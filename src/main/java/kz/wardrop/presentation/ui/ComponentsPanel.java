package kz.wardrop.presentation.ui;

import com.formdev.flatlaf.FlatClientProperties;
import kz.wardrop.application.service.StoreService;
import kz.wardrop.domain.entity.Product;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;

/**
 * Страница «Предзаказ» с компонентами Java Swing (из работы по Java Swing).
 * JComboBox, JCheckBox, JRadioButton, JSpinner, JTextArea, JProgressBar, JTabbedPane
 * и кнопка Submit, которая собирает данные и показывает их в JOptionPane.
 */
public class ComponentsPanel extends JPanel {
    private static final String[] SIZES = {"XS", "S", "M", "L", "XL"};
    private static final String[] DELIVERY = {"Самовывоз из шоурума", "Курьер по Алматы", "Казпочта по Казахстану"};
    private static final int GIFT_PRICE = 990;
    private static final int EXPRESS_PRICE = 1500;
    private static final int COMMENT_LIMIT = 300;

    private final StoreService store;

    private final JTabbedPane tabs = new JTabbedPane();
    private final JTextField nameField = new JTextField();
    private final JComboBox<Product> productBox = new JComboBox<>();
    private final ButtonGroup sizeGroup = new ButtonGroup();
    private final List<JRadioButton> sizeButtons = new ArrayList<>();
    private final JSpinner quantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 10, 1));
    private final JComboBox<String> deliveryBox = new JComboBox<>(DELIVERY);
    private final JCheckBox giftBox = new JCheckBox("Подарочная упаковка  (+990 тг.)");
    private final JCheckBox expressBox = new JCheckBox("Экспресс-доставка за 1 день  (+1 500 тг.)");
    private final JCheckBox newsBox = new JCheckBox("Подписаться на новинки Wardrop");
    private final JTextArea commentArea = new JTextArea(7, 40);
    private final JLabel commentCounter = AppStyle.hint("0 / " + COMMENT_LIMIT);
    private final JProgressBar progressBar = new JProgressBar(0, 100);
    private final JLabel progressCaption = AppStyle.caption("Заполнение формы");
    private final JLabel totalLabel = AppStyle.label("Итого: 0 тг.", AppStyle.font(Font.BOLD, 20f), AppStyle.TEXT);

    public ComponentsPanel(StoreService store) {
        this.store = store;
        setLayout(new BorderLayout(0, 14));
        setOpaque(false);

        applyStyles();

        AppStyle.styleTabbedPane(tabs);
        tabs.addTab("1. Покупатель и товар", createProductTab());
        tabs.addTab("2. Доставка и опции", createDeliveryTab());
        tabs.addTab("3. Комментарий", createCommentTab());

        JPanel tabsCard = AppStyle.card(6);
        tabsCard.setLayout(new BorderLayout());
        tabsCard.add(tabs, BorderLayout.CENTER);

        add(tabsCard, BorderLayout.CENTER);
        add(createBottomBar(), BorderLayout.SOUTH);

        addListeners();
        updateState();
    }

    // ===================== Оформление через AppStyle =====================

    private void applyStyles() {
        AppStyle.styleTextField(nameField, "Например: Айгерим Сапарова");
        AppStyle.styleComboBox(productBox);
        productBox.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Выберите товар");
        productBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Product) {
                    Product p = (Product) value;
                    setText(p.getName() + "  —  " + Renderers.money(p.getPrice()) + "  (" + p.getCategory() + ")");
                } else if (value == null) {
                    setText("Выберите товар");
                }
                return this;
            }
        });
        AppStyle.styleSpinner(quantitySpinner);
        AppStyle.styleComboBox(deliveryBox);
        deliveryBox.setSelectedIndex(-1);
        deliveryBox.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Выберите способ получения");
        AppStyle.styleCheckBox(giftBox);
        AppStyle.styleCheckBox(expressBox);
        AppStyle.styleCheckBox(newsBox);
        AppStyle.styleTextArea(commentArea);
        AppStyle.styleProgressBar(progressBar);
        for (String size : SIZES) {
            JRadioButton radio = new JRadioButton(size);
            radio.setActionCommand(size);
            AppStyle.styleRadioButton(radio);
            sizeGroup.add(radio);
            sizeButtons.add(radio);
        }
    }

    // ===================== Вкладки =====================

    private JPanel createProductTab() {
        JPanel sizes = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        sizes.setOpaque(false);
        for (JRadioButton radio : sizeButtons) {
            sizes.add(radio);
            sizes.add(Box.createHorizontalStrut(14));
        }

        JPanel form = formPanel();
        addRow(form, 0, "Имя покупателя *", nameField);
        addRow(form, 1, "Товар *", productBox);
        addRow(form, 2, "Размер *", sizes);
        addRow(form, 3, "Количество", quantitySpinner);
        addHint(form, 4, "JTextField · JComboBox · JRadioButton (ButtonGroup) · JSpinner");
        return form;
    }

    private JPanel createDeliveryTab() {
        JPanel options = new JPanel();
        options.setOpaque(false);
        options.setLayout(new BoxLayout(options, BoxLayout.Y_AXIS));
        options.add(giftBox);
        options.add(Box.createVerticalStrut(6));
        options.add(expressBox);
        options.add(Box.createVerticalStrut(6));
        options.add(newsBox);

        JPanel form = formPanel();
        addRow(form, 0, "Способ получения *", deliveryBox);
        addRow(form, 1, "Дополнительно", options);
        addHint(form, 2, "JComboBox · JCheckBox");
        return form;
    }

    private JPanel createCommentTab() {
        JScrollPane scroll = new JScrollPane(commentArea);
        AppStyle.styleScrollPane(scroll, AppStyle.ARC);
        scroll.setPreferredSize(new Dimension(560, 150));

        JPanel form = formPanel();
        addRow(form, 0, "Комментарий к заказу", scroll);
        addRow(form, 1, "", commentCounter);
        addHint(form, 2, "JTextArea внутри JScrollPane, перенос строк по словам");
        return form;
    }

    private JPanel createBottomBar() {
        JPanel bar = AppStyle.card(12);
        bar.setLayout(new BorderLayout(24, 0));

        JPanel progressBox = new JPanel();
        progressBox.setOpaque(false);
        progressBox.setLayout(new BoxLayout(progressBox, BoxLayout.Y_AXIS));
        progressCaption.setAlignmentX(Component.LEFT_ALIGNMENT);
        progressBar.setAlignmentX(Component.LEFT_ALIGNMENT);
        progressBox.add(progressCaption);
        progressBox.add(Box.createVerticalStrut(6));
        progressBox.add(progressBar);

        JButton clear = AppStyle.button("Очистить", "Сбросить все поля формы");
        JButton submit = AppStyle.primaryButton("Submit", "Собрать данные формы и показать их");
        clear.addActionListener(e -> clearForm());
        submit.addActionListener(e -> submit());

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.setOpaque(false);
        right.add(totalLabel);
        right.add(Box.createHorizontalStrut(8));
        right.add(clear);
        right.add(submit);

        bar.add(progressBox, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private JPanel formPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));
        return panel;
    }

    private void addRow(JPanel form, int row, String label, JComponent field) {
        GridBagConstraints left = new GridBagConstraints();
        left.gridx = 0;
        left.gridy = row;
        left.anchor = GridBagConstraints.FIRST_LINE_END;
        left.insets = new Insets(14, 0, 8, 18);
        form.add(AppStyle.fieldLabel(label), left);

        GridBagConstraints right = new GridBagConstraints();
        right.gridx = 1;
        right.gridy = row;
        right.weightx = 1;
        right.anchor = GridBagConstraints.LINE_START;
        right.fill = field instanceof JSpinner ? GridBagConstraints.NONE : GridBagConstraints.HORIZONTAL;
        right.insets = new Insets(8, 0, 8, 0);
        form.add(field, right);
    }

    private void addHint(JPanel form, int row, String text) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 1;
        c.gridy = row;
        c.weighty = 1;
        c.anchor = GridBagConstraints.FIRST_LINE_START;
        c.insets = new Insets(12, 0, 0, 0);
        form.add(AppStyle.hint("Компоненты: " + text), c);
    }

    // ===================== Логика страницы =====================

    private void addListeners() {
        DocumentListener onText = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                updateState();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                updateState();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                updateState();
            }
        };
        nameField.getDocument().addDocumentListener(onText);
        commentArea.getDocument().addDocumentListener(onText);
        productBox.addActionListener(e -> updateState());
        deliveryBox.addActionListener(e -> updateState());
        quantitySpinner.addChangeListener(e -> updateState());
        giftBox.addActionListener(e -> updateState());
        expressBox.addActionListener(e -> updateState());
        for (JRadioButton radio : sizeButtons) {
            radio.addActionListener(e -> updateState());
        }
    }

    /** Загружает товары из базы через контроллер (вызывается при открытии страницы). */
    public void reloadProducts() {
        Product selected = (Product) productBox.getSelectedItem();
        {
            List<Product> products = store.getAvailableProducts();
            productBox.removeAllItems();
            for (Product p : products) {
                productBox.addItem(p);
            }
            productBox.setSelectedIndex(-1);
            if (selected != null) {
                for (int i = 0; i < productBox.getItemCount(); i++) {
                    if (productBox.getItemAt(i).getId() == selected.getId()) {
                        productBox.setSelectedIndex(i);
                    }
                }
            }
        }
        updateState();
    }

    private String selectedSize() {
        return sizeGroup.getSelection() == null ? null : sizeGroup.getSelection().getActionCommand();
    }

    private double total() {
        Product product = (Product) productBox.getSelectedItem();
        if (product == null) {
            return 0;
        }
        double sum = product.getPrice() * (Integer) quantitySpinner.getValue();
        if (giftBox.isSelected()) {
            sum += GIFT_PRICE;
        }
        if (expressBox.isSelected()) {
            sum += EXPRESS_PRICE;
        }
        return sum;
    }

    /** Пересчитывает JProgressBar (сколько полей заполнено), итоговую сумму и счётчик символов. */
    private void updateState() {
        boolean[] filled = {
                !nameField.getText().trim().isEmpty(),
                productBox.getSelectedItem() != null,
                selectedSize() != null,
                deliveryBox.getSelectedItem() != null,
                !commentArea.getText().trim().isEmpty()
        };
        int count = 0;
        for (boolean f : filled) {
            if (f) {
                count++;
            }
        }
        int percent = count * 100 / filled.length;
        progressBar.setValue(percent);
        progressBar.setString(percent + "%");
        progressCaption.setText(("Заполнение формы: " + count + " из " + filled.length + " полей").toUpperCase());

        totalLabel.setText("Итого: " + Renderers.money(total()));

        int length = commentArea.getText().length();
        commentCounter.setText(length + " / " + COMMENT_LIMIT);
        commentCounter.setForeground(length > COMMENT_LIMIT ? AppStyle.DANGER : AppStyle.MUTED);
    }

    /** Submit: собирает выбранные и введённые данные и показывает их в JOptionPane. */
    private void submit() {
        List<String> missing = new ArrayList<>();
        int firstTab = -1;
        if (nameField.getText().trim().isEmpty()) {
            missing.add("имя покупателя");
            firstTab = 0;
        }
        if (productBox.getSelectedItem() == null) {
            missing.add("товар");
            firstTab = firstTab < 0 ? 0 : firstTab;
        }
        if (selectedSize() == null) {
            missing.add("размер");
            firstTab = firstTab < 0 ? 0 : firstTab;
        }
        if (deliveryBox.getSelectedItem() == null) {
            missing.add("способ получения");
            firstTab = firstTab < 0 ? 1 : firstTab;
        }
        if (commentArea.getText().length() > COMMENT_LIMIT) {
            missing.add("комментарий короче " + COMMENT_LIMIT + " символов");
            firstTab = firstTab < 0 ? 2 : firstTab;
        }
        if (!missing.isEmpty()) {
            tabs.setSelectedIndex(firstTab);
            JOptionPane.showMessageDialog(this, "Заполните: " + String.join(", ", missing) + ".",
                    "Проверьте данные", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Product product = (Product) productBox.getSelectedItem();
        int quantity = (Integer) quantitySpinner.getValue();
        List<String> options = new ArrayList<>();
        if (giftBox.isSelected()) {
            options.add("подарочная упаковка");
        }
        if (expressBox.isSelected()) {
            options.add("экспресс-доставка");
        }
        if (newsBox.isSelected()) {
            options.add("подписка на новинки");
        }
        String comment = commentArea.getText().trim();

        String html = "<html><body style='width:360px'>"
                + "<table cellpadding='3'>"
                + row("Покупатель", nameField.getText().trim())
                + row("Товар", product.getName())
                + row("Размер", selectedSize())
                + row("Количество", quantity + " шт. × " + Renderers.money(product.getPrice()))
                + row("Получение", (String) deliveryBox.getSelectedItem())
                + row("Опции", options.isEmpty() ? "нет" : String.join(", ", options))
                + row("Комментарий", comment.isEmpty() ? "—" : escape(comment))
                + "</table><br><b style='font-size:13px'>Итого: " + Renderers.money(total()) + "</b>"
                + "</body></html>";
        JOptionPane.showMessageDialog(this, html, "Предзаказ сформирован", JOptionPane.INFORMATION_MESSAGE);
    }

    private static String row(String label, String value) {
        return "<tr><td style='color:#666C7A'>" + label + "</td><td><b>" + value + "</b></td></tr>";
    }

    private static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br>");
    }

    private void clearForm() {
        nameField.setText("");
        productBox.setSelectedIndex(-1);
        sizeGroup.clearSelection();
        quantitySpinner.setValue(1);
        deliveryBox.setSelectedIndex(-1);
        giftBox.setSelected(false);
        expressBox.setSelected(false);
        newsBox.setSelected(false);
        commentArea.setText("");
        tabs.setSelectedIndex(0);
        updateState();
    }
}
