package kz.wardrop.presentation.ui;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.ui.FlatLineBorder;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.table.JTableHeader;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;
import java.util.Map;

/**
 * Единое оформление всего приложения: цвета, шрифты и стили компонентов.
 * Все окна и панели получают внешний вид только через методы этого класса.
 */
public final class AppStyle {

    // ===== 1. Основные цвета =====
    public static final Color BACKGROUND = new Color(0xF2F3F6);    // фон страниц
    public static final Color PRIMARY = new Color(0x2741E0);       // основной (акцентный) цвет
    public static final Color PRIMARY_HOVER = new Color(0x1F35BF);
    public static final Color PRIMARY_LIGHT = new Color(0xDCE2FB);  // выделение строк, мягкий фон
    public static final Color TEXT = new Color(0x14161B);          // основной текст
    public static final Color MUTED = new Color(0x666C7A);         // второстепенный текст
    public static final Color SIDEBAR = new Color(0x16181D);       // боковое меню
    public static final Color SIDEBAR_TEXT = new Color(0xC6CAD3);
    public static final Color SIDEBAR_CAPTION = new Color(0x80858F);
    public static final Color CARD = Color.WHITE;                  // карточки и формы
    public static final Color BORDER = new Color(0xDCDFE6);        // рамки
    public static final Color TABLE_HEADER = new Color(0xF7F8FA);
    public static final Color DANGER = new Color(0xC2352A);        // удаление и ошибки
    public static final Color SUCCESS = new Color(0x157A45);
    public static final Color YELLOW = new Color(0xFFD23A);        // фирменная полоска Wardrop

    // ===== 2. Размеры =====
    public static final int ARC = 10;              // скругление полей и кнопок
    public static final int CARD_ARC = 14;         // скругление карточек
    public static final int FIELD_HEIGHT = 34;
    public static final int BUTTON_HEIGHT = 36;
    public static final int ROW_HEIGHT = 32;

    private static final String HEX_PRIMARY = "#2741E0";

    private AppStyle() {
    }

    /** Включает тему FlatLaf и общие настройки Swing. Вызывается один раз в Main. */
    public static void install() {
        FlatLaf.setGlobalExtraDefaults(Map.of("@accentColor", HEX_PRIMARY));
        FlatLightLaf.setup();
        UIManager.put("defaultFont", UIManager.getFont("defaultFont").deriveFont(14f));
        UIManager.put("Button.arc", ARC);
        UIManager.put("Component.arc", ARC);
        UIManager.put("TextComponent.arc", ARC);
        UIManager.put("ScrollBar.width", 12);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("OptionPane.buttonAreaBorder", new EmptyBorder(12, 0, 0, 0));
    }

    // ===== 3. Шрифты =====
    public static Font font(int style, float size) {
        return UIManager.getFont("defaultFont").deriveFont(style, size);
    }

    public static Font titleFont() {
        return font(Font.BOLD, 24f);
    }

    public static Font headingFont() {
        return font(Font.BOLD, 16f);
    }

    public static Font bodyFont() {
        return font(Font.PLAIN, 14f);
    }

    public static Font boldFont() {
        return font(Font.BOLD, 14f);
    }

    public static Font smallFont() {
        return font(Font.PLAIN, 12.5f);
    }

    public static Font captionFont() {
        return font(Font.BOLD, 11.5f);
    }

    // ===== 4. Надписи =====
    public static JLabel label(String text, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    public static JLabel title(String text) {
        return label(text, titleFont(), TEXT);
    }

    public static JLabel subtitle(String text) {
        return label(text, bodyFont(), MUTED);
    }

    public static JLabel heading(String text) {
        return label(text, headingFont(), TEXT);
    }

    public static JLabel fieldLabel(String text) {
        return label(text, boldFont(), TEXT);
    }

    public static JLabel hint(String text) {
        return label(text, smallFont(), MUTED);
    }

    public static JLabel caption(String text) {
        return label(text.toUpperCase(), captionFont(), MUTED);
    }

    // ===== 5. Кнопки =====
    public static JButton button(String text, String tooltip) {
        JButton button = new JButton(text);
        button.setToolTipText(tooltip);
        button.setFocusable(false);
        button.setFont(boldFont());
        button.setPreferredSize(new Dimension(Math.max(108, text.length() * 10 + 40), BUTTON_HEIGHT));
        return button;
    }

    public static JButton primaryButton(String text, String tooltip) {
        JButton button = button(text, tooltip);
        button.putClientProperty(FlatClientProperties.STYLE,
                "background:#2741E0; foreground:#FFFFFF; borderWidth:0; hoverBackground:#1F35BF; pressedBackground:#1A2DA3");
        return button;
    }

    public static JButton dangerButton(String text, String tooltip) {
        JButton button = button(text, tooltip);
        button.putClientProperty(FlatClientProperties.STYLE,
                "foreground:#C2352A; borderColor:#E9B9B4; hoverBorderColor:#C2352A");
        return button;
    }

    public static JToggleButton sidebarButton(String text) {
        JToggleButton button = new JToggleButton(text);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFont(font(Font.BOLD, 14.5f));
        button.setFocusable(false);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        button.setPreferredSize(new Dimension(188, 40));
        button.putClientProperty(FlatClientProperties.STYLE,
                "background:#16181D; foreground:#C6CAD3; hoverBackground:#252932; pressedBackground:#252932;"
                        + "selectedBackground:#2741E0; selectedForeground:#FFFFFF; borderWidth:0; focusWidth:0;"
                        + "innerFocusWidth:0; arc:10; margin:8,14,8,14");
        return button;
    }

    // ===== 6. Карточки =====
    public static void styleCard(JComponent component, int padding) {
        component.setOpaque(true);
        component.setBackground(CARD);
        component.setBorder(new FlatLineBorder(new Insets(padding, padding + 4, padding, padding + 4), BORDER, 1, CARD_ARC));
    }

    public static JPanel card(int padding) {
        JPanel panel = new JPanel();
        styleCard(panel, padding);
        return panel;
    }

    // ===== 7. Таблицы и заголовки таблиц =====
    public static void styleTable(JTable table) {
        table.setFont(bodyFont());
        table.setRowHeight(ROW_HEIGHT);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setGridColor(new Color(0xECEEF2));
        table.setSelectionBackground(PRIMARY_LIGHT);
        table.setSelectionForeground(TEXT);
        table.setFillsViewportHeight(true);
        styleTableHeader(table.getTableHeader());
    }

    public static void styleTableHeader(JTableHeader header) {
        header.setFont(font(Font.BOLD, 13f));
        header.setBackground(TABLE_HEADER);
        header.setForeground(TEXT);
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 36));
    }

    // ===== 8. Текстовые поля =====
    public static void styleTextField(JTextField field, String placeholder) {
        field.setFont(bodyFont());
        field.setPreferredSize(new Dimension(280, FIELD_HEIGHT));
        if (placeholder != null) {
            field.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        }
        field.putClientProperty(FlatClientProperties.STYLE, "arc:" + ARC);
    }

    public static JTextField searchField(String placeholder) {
        JTextField field = new JTextField();
        styleTextField(field, placeholder);
        field.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
        field.setPreferredSize(new Dimension(300, BUTTON_HEIGHT));
        return field;
    }

    // ===== 9. ComboBox, CheckBox, RadioButton =====
    public static void styleComboBox(JComboBox<?> comboBox) {
        comboBox.setFont(bodyFont());
        comboBox.setPreferredSize(new Dimension(280, FIELD_HEIGHT));
        comboBox.putClientProperty(FlatClientProperties.STYLE, "arc:" + ARC);
    }

    public static void styleCheckBox(JCheckBox checkBox) {
        checkBox.setFont(bodyFont());
        checkBox.setForeground(TEXT);
        checkBox.setOpaque(false);
        checkBox.setFocusPainted(false);
        checkBox.setIconTextGap(10);
    }

    public static void styleRadioButton(JRadioButton radioButton) {
        radioButton.setFont(boldFont());
        radioButton.setForeground(TEXT);
        radioButton.setOpaque(false);
        radioButton.setFocusPainted(false);
        radioButton.setIconTextGap(8);
    }

    // ===== 10. Spinner, TextArea, ProgressBar =====
    public static void styleSpinner(JSpinner spinner) {
        spinner.setFont(bodyFont());
        spinner.setPreferredSize(new Dimension(110, FIELD_HEIGHT));
        spinner.putClientProperty(FlatClientProperties.STYLE, "arc:" + ARC);
    }

    public static void styleTextArea(JTextArea area) {
        area.setFont(bodyFont());
        area.setForeground(TEXT);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setMargin(new Insets(10, 12, 10, 12));
    }

    public static void styleProgressBar(JProgressBar bar) {
        bar.setFont(font(Font.BOLD, 12f));
        bar.setForeground(PRIMARY);
        bar.setBackground(new Color(0xE6E8EE));
        bar.setStringPainted(true);
        bar.setBorderPainted(false);
        bar.setPreferredSize(new Dimension(320, 22));
        bar.putClientProperty(FlatClientProperties.STYLE, "arc:999");
    }

    // ===== 11. Вкладки и области прокрутки =====
    public static void styleTabbedPane(JTabbedPane tabs) {
        tabs.setFont(boldFont());
        tabs.setBackground(CARD);
        tabs.putClientProperty(FlatClientProperties.STYLE,
                "tabHeight:42; tabSelectionHeight:3; underlineColor:#2741E0; selectedForeground:#2741E0;"
                        + "hoverColor:#EEF0F6; tabInsets:4,18,4,18; contentAreaColor:#DCDFE6");
    }

    public static void styleScrollPane(JScrollPane scroll, int arc) {
        scroll.setBorder(new FlatLineBorder(new Insets(1, 1, 1, 1), BORDER, 1, arc));
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.getViewport().setBackground(CARD);
    }
}
