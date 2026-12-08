package kz.wardrop;

import kz.wardrop.presentation.ui.AppStyle;
import kz.wardrop.presentation.ui.LoginFrame;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            AppStyle.install();
            AppContext context = new AppContext();
            new LoginFrame(context).setVisible(true);
        });
    }
}
