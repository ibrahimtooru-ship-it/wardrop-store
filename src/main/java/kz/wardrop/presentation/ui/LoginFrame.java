package kz.wardrop.presentation.ui;

import kz.wardrop.AppContext;
import kz.wardrop.domain.entity.User;
import kz.wardrop.domain.exception.DataAccessException;
import kz.wardrop.domain.exception.StoreException;
import kz.wardrop.presentation.controller.AuthController;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;

/** Окно входа и регистрации (пункты Register / Login из первого проекта). */
public class LoginFrame extends JFrame {
    private final AppContext context;
    private final AuthController auth;

    private final JTextField loginUser = new JTextField();
    private final JPasswordField loginPass = new JPasswordField();
    private final JTextField regUser = new JTextField();
    private final JTextField regName = new JTextField();
    private final JPasswordField regPass = new JPasswordField();
    private final JPasswordField regRepeat = new JPasswordField();
    private final JTabbedPane tabs = new JTabbedPane();

    public LoginFrame(AppContext context) {
        super("Wardrop — вход");
        this.context = context;
        this.auth = new AuthController(context.getAuthService());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(960, 600);
        setMinimumSize(new Dimension(860, 560));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.add(createBrand(), BorderLayout.WEST);
        root.add(createForms(), BorderLayout.CENTER);
        setContentPane(root);
    }

    private JPanel createBrand() {
        JPanel brand = new JPanel();
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        brand.setBackground(AppStyle.SIDEBAR);
        brand.setBorder(new EmptyBorder(48, 40, 40, 40));
        brand.setPreferredSize(new Dimension(380, 0));

        JLabel logo = AppStyle.label("WARDROP", AppStyle.font(Font.BOLD, 40f), Color.WHITE);
        JLabel tagline = AppStyle.label("Online Clothing Store", AppStyle.font(Font.PLAIN, 16f), AppStyle.SIDEBAR_TEXT);
        JPanel stripe = new JPanel();
        stripe.setBackground(AppStyle.YELLOW);
        stripe.setMaximumSize(new Dimension(56, 5));
        JLabel text = AppStyle.label("<html><body style='width:280px'>Магазин уличной одежды: каталог, корзина, "
                + "заказы и оплата. Данные хранятся в MySQL.</body></html>", AppStyle.bodyFont(), AppStyle.SIDEBAR_TEXT);
        JLabel demo = AppStyle.label("<html><body style='width:280px'><b>Демо-доступ</b><br>"
                + "покупатель: aigerim / aigerim123<br>администратор: admin / admin123</body></html>",
                AppStyle.smallFont(), AppStyle.SIDEBAR_CAPTION);

        for (JComponent c : new JComponent[]{logo, tagline, stripe, text, demo}) {
            c.setAlignmentX(Component.LEFT_ALIGNMENT);
        }
        brand.add(logo);
        brand.add(Box.createVerticalStrut(6));
        brand.add(tagline);
        brand.add(Box.createVerticalStrut(18));
        brand.add(stripe);
        brand.add(Box.createVerticalStrut(28));
        brand.add(text);
        brand.add(Box.createVerticalGlue());
        brand.add(demo);
        return brand;
    }

    private JPanel createForms() {
        AppStyle.styleTabbedPane(tabs);
        tabs.addTab("Вход", loginTab());
        tabs.addTab("Регистрация", registerTab());

        JPanel card = AppStyle.card(8);
        card.setLayout(new BorderLayout());
        card.add(tabs, BorderLayout.CENTER);
        card.setPreferredSize(new Dimension(440, 430));

        JPanel center = new JPanel(new GridBagLayout());
        center.setBackground(AppStyle.BACKGROUND);
        center.add(card);
        return center;
    }

    private JPanel loginTab() {
        AppStyle.styleTextField(loginUser, "логин");
        AppStyle.styleTextField(loginPass, "пароль");
        JButton enter = AppStyle.primaryButton("Войти", "Войти в магазин");
        enter.addActionListener(e -> doLogin());
        loginPass.addActionListener(e -> doLogin());
        loginUser.addActionListener(e -> loginPass.requestFocusInWindow());
        return formColumn(AppStyle.heading("Вход в аккаунт"),
                AppStyle.hint("Покупатель или администратор"),
                AppStyle.fieldLabel("Логин"), loginUser,
                AppStyle.fieldLabel("Пароль"), loginPass, enter);
    }

    private JPanel registerTab() {
        AppStyle.styleTextField(regUser, "латиница и цифры, от 3 символов");
        AppStyle.styleTextField(regName, "Имя и фамилия");
        AppStyle.styleTextField(regPass, "не менее 4 символов");
        AppStyle.styleTextField(regRepeat, "повторите пароль");
        JButton register = AppStyle.primaryButton("Зарегистрироваться", "Создать аккаунт покупателя");
        register.addActionListener(e -> doRegister());
        regRepeat.addActionListener(e -> doRegister());
        return formColumn(AppStyle.heading("Новый покупатель"),
                AppStyle.hint("Покупатели получают скидку 5% на все заказы"),
                AppStyle.fieldLabel("Логин"), regUser,
                AppStyle.fieldLabel("Имя"), regName,
                AppStyle.fieldLabel("Пароль"), regPass,
                AppStyle.fieldLabel("Повтор пароля"), regRepeat, register);
    }

    private JPanel formColumn(JComponent... components) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(22, 26, 22, 26));
        for (int i = 0; i < components.length; i++) {
            JComponent c = components[i];
            c.setAlignmentX(Component.LEFT_ALIGNMENT);
            if (c instanceof JTextField || c instanceof JButton) {
                c.setMaximumSize(new Dimension(Integer.MAX_VALUE, AppStyle.BUTTON_HEIGHT));
            }
            if (c instanceof JButton) {
                panel.add(Box.createVerticalStrut(14));
            }
            panel.add(c);
            panel.add(Box.createVerticalStrut(i == 0 ? 2 : (c instanceof JLabel ? 6 : 10)));
        }
        return panel;
    }

    private void doLogin() {
        try {
            User user = auth.login(loginUser.getText(), loginPass.getPassword());
            openDashboard(user);
        } catch (StoreException e) {
            showError(e);
        }
    }

    private void doRegister() {
        try {
            auth.register(regUser.getText(), regName.getText(), regPass.getPassword(), regRepeat.getPassword());
            JOptionPane.showMessageDialog(this, "Аккаунт создан. Теперь войдите под своим логином.",
                    "Регистрация", JOptionPane.INFORMATION_MESSAGE);
            loginUser.setText(regUser.getText().trim());
            loginPass.setText("");
            regPass.setText("");
            regRepeat.setText("");
            tabs.setSelectedIndex(0);
            loginPass.requestFocusInWindow();
        } catch (StoreException e) {
            showError(e);
        }
    }

    private void showError(StoreException e) {
        boolean db = e instanceof DataAccessException;
        JOptionPane.showMessageDialog(this, e.getMessage(), db ? "Нет подключения к базе данных" : "Ошибка",
                db ? JOptionPane.ERROR_MESSAGE : JOptionPane.WARNING_MESSAGE);
    }

    private void openDashboard(User user) {
        Dashboard dashboard = new Dashboard(context, user);
        dashboard.setVisible(true);
        dashboard.start();
        dispose();
    }
}
