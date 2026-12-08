package kz.wardrop.presentation.ui;

import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.function.Supplier;

public class FormDialog {
    private final JPanel panel = new JPanel(new GridBagLayout());
    private int row = 0;

    public FormDialog() {
        panel.setBorder(new EmptyBorder(6, 4, 6, 4));
    }

    public void addField(String label, JComponent field) {
        if (field instanceof JTextField) {
            AppStyle.styleTextField((JTextField) field, null);
        } else if (field instanceof JComboBox) {
            AppStyle.styleComboBox((JComboBox<?>) field);
        } else if (field instanceof JSpinner) {
            AppStyle.styleSpinner((JSpinner) field);
        }

        GridBagConstraints left = new GridBagConstraints();
        left.gridx = 0;
        left.gridy = row;
        left.anchor = GridBagConstraints.LINE_END;
        left.insets = new Insets(6, 0, 6, 12);
        panel.add(AppStyle.label(label, AppStyle.bodyFont(), AppStyle.TEXT), left);

        GridBagConstraints right = new GridBagConstraints();
        right.gridx = 1;
        right.gridy = row;
        right.fill = GridBagConstraints.HORIZONTAL;
        right.weightx = 1;
        right.insets = new Insets(6, 0, 6, 0);
        panel.add(field, right);
        row++;
    }

    public void addHint(String text) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 1;
        c.gridy = row++;
        c.anchor = GridBagConstraints.LINE_START;
        c.insets = new Insets(2, 0, 4, 0);
        panel.add(AppStyle.hint(text), c);
    }

    public JPanel getPanel() {
        return panel;
    }

    public boolean show(Component parent, String title, Supplier<String> validator) {
        while (true) {
            int result = JOptionPane.showConfirmDialog(parent, panel, title,
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) {
                return false;
            }
            String error = validator.get();
            if (error == null) {
                return true;
            }
            JOptionPane.showMessageDialog(parent, error, "Проверьте данные", JOptionPane.WARNING_MESSAGE);
        }
    }
}
