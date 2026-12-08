package kz.wardrop.presentation.ui;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Font;

public class StatCard extends JPanel {
    private final JLabel titleLabel;
    private final JLabel valueLabel;
    private final JLabel subLabel;

    public StatCard(String title) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        AppStyle.styleCard(this, 14);

        valueLabel = AppStyle.label("—", AppStyle.font(Font.BOLD, 24f), AppStyle.TEXT);
        subLabel = AppStyle.hint(" ");

        titleLabel = AppStyle.caption(title);
        add(titleLabel);
        add(Box.createVerticalStrut(6));
        add(valueLabel);
        add(Box.createVerticalStrut(2));
        add(subLabel);
    }

    public void setTitle(String title) {
        titleLabel.setText(title.toUpperCase());
    }

    public void setValue(String value, String sub) {
        valueLabel.setText(value);
        subLabel.setText(sub == null || sub.isEmpty() ? " " : sub);
    }
}
