package kz.wardrop.presentation.ui;

import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class Renderers {
    private static final NumberFormat MONEY = NumberFormat.getIntegerInstance(Locale.forLanguageTag("ru-RU"));
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private Renderers() {
    }

    public static String money(double value) {
        return MONEY.format(Math.round(value)) + " тг.";
    }

    public static DefaultTableCellRenderer moneyRenderer() {
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object value) {
                setText(value instanceof Number ? money(((Number) value).doubleValue()) : "");
            }
        };
        renderer.setHorizontalAlignment(SwingConstants.RIGHT);
        return renderer;
    }

    public static DefaultTableCellRenderer dateRenderer() {
        return new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object value) {
                setText(value instanceof LocalDateTime ? ((LocalDateTime) value).format(DATE) : "");
            }
        };
    }

    public static DefaultTableCellRenderer stockRenderer(int threshold) {
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                int stock = value instanceof Number ? ((Number) value).intValue() : 0;
                setForeground(stock <= threshold ? AppStyle.DANGER : AppStyle.TEXT);
                setFont(getFont().deriveFont(stock <= threshold ? Font.BOLD : Font.PLAIN));
                return this;
            }
        };
        renderer.setHorizontalAlignment(SwingConstants.CENTER);
        return renderer;
    }

    public static DefaultTableCellRenderer centerRenderer() {
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer();
        renderer.setHorizontalAlignment(SwingConstants.CENTER);
        return renderer;
    }

    public static DefaultTableCellRenderer statusRenderer() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setFont(getFont().deriveFont(Font.BOLD));
                Color color;
                switch (String.valueOf(value)) {
                    case "Новый" -> color = AppStyle.PRIMARY;
                    case "Оплачен" -> color = AppStyle.SUCCESS;
                    case "Администратор" -> color = new Color(0x6B3FC4);
                    case "Покупатель" -> color = AppStyle.TEXT;
                    default -> color = AppStyle.DANGER;
                }
                setForeground(color);
                return this;
            }
        };
    }
}
