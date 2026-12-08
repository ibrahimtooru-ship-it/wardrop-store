package kz.wardrop.presentation.ui;

import kz.wardrop.AppContext;
import kz.wardrop.application.dto.LowStockReport;
import kz.wardrop.application.dto.StatsDto;
import kz.wardrop.application.event.StoreEvent;
import kz.wardrop.application.event.StoreEventType;
import kz.wardrop.application.event.StoreObserver;
import kz.wardrop.application.service.StatsService;
import kz.wardrop.application.task.DataLoaderTask;
import kz.wardrop.domain.entity.Cart;
import kz.wardrop.domain.entity.CartListener;
import kz.wardrop.domain.entity.Customer;
import kz.wardrop.domain.entity.Order;
import kz.wardrop.domain.entity.OrderStatus;
import kz.wardrop.domain.entity.User;
import kz.wardrop.domain.exception.StoreException;
import kz.wardrop.presentation.controller.Controller;
import kz.wardrop.presentation.controller.CustomerOrderController;
import kz.wardrop.presentation.controller.OrderAdminController;
import kz.wardrop.presentation.controller.ProductController;
import kz.wardrop.presentation.controller.ShopController;
import kz.wardrop.presentation.controller.UserController;

import javax.swing.AbstractButton;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.RowFilter;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.regex.Pattern;

/**
 * Главное окно. Только интерфейс: меню, страницы и обработчики кнопок.
 * Окно — наблюдатель (Observer): обновляется по событиям сервисов и корзины.
 */
public class Dashboard extends JFrame implements StoreObserver, CartListener {
    public static final String CATALOG = "Каталог";
    public static final String CART = "Корзина";
    public static final String MY_ORDERS = "Мои заказы";
    public static final String PREORDER = "Предзаказ";
    public static final String PRODUCTS = "Товары";
    public static final String ORDERS = "Заказы";
    public static final String USERS = "Пользователи";
    public static final String STOCK = "Склад";
    public static final String ABOUT = "О программе";

    private final AppContext context;
    private final User user;
    private final Customer customer;

    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final JLabel pageTitle = AppStyle.title("");
    private final JLabel pageSubtitle = AppStyle.subtitle("");
    private final Map<String, String> subtitles = new LinkedHashMap<>();
    private final Map<String, JToggleButton> navButtons = new LinkedHashMap<>();
    private final Map<String, JTable> tables = new LinkedHashMap<>();
    private final ButtonGroup navGroup = new ButtonGroup();
    private final List<Controller<?>> adminControllers = new ArrayList<>();
    private final StatCard[] statCards = {new StatCard(" "), new StatCard(" "), new StatCard(" "), new StatCard(" ")};

    private final JPanel loadingBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
    private final JLabel lowStockBanner = new JLabel();

    // страницы покупателя
    private ShopController shop;
    private CustomerOrderController myOrders;
    private CatalogPage catalogPage;
    private CartPage cartPage;
    private MyOrdersPage myOrdersPage;
    private ComponentsPanel preorderPanel;
    // страницы администратора
    private ProductController productController;
    private OrderAdminController orderController;
    private UserController userController;
    private StockPage stockPage;

    public Dashboard(AppContext context, User user) {
        super("Wardrop — " + user.getRoleTitle().toLowerCase() + " " + user.getFullName());
        this.context = context;
        this.user = user;
        this.customer = user instanceof Customer ? (Customer) user : null;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 800);
        setMinimumSize(new Dimension(1100, 680));
        setLocationRelativeTo(null);

        if (customer != null) {
            buildCustomerPages();
        } else {
            buildAdminPages();
        }
        subtitles.put(ABOUT, "Как устроен проект");
        content.add(new AboutPanel(), ABOUT);
        content.setOpaque(false);

        JPanel root = new JPanel(new BorderLayout());
        root.add(createSidebar(), BorderLayout.WEST);
        root.add(createMain(), BorderLayout.CENTER);
        setContentPane(root);
        showPage(customer != null ? CATALOG : PRODUCTS);
    }

    // ===================== Страницы =====================

    private void buildCustomerPages() {
        shop = new ShopController(context.getStoreService(), context.getOrderService(), customer);
        myOrders = new CustomerOrderController(context.getOrderService(), customer);
        catalogPage = new CatalogPage(shop);
        cartPage = new CartPage(shop, () -> showPage(MY_ORDERS));
        myOrdersPage = new MyOrdersPage(myOrders);
        preorderPanel = new ComponentsPanel(context.getStoreService());

        addPage(CATALOG, "Товары магазина: поиск, фильтры и сортировка", catalogPage);
        addPage(CART, "Проверьте товары и оформите заказ", cartPage);
        addPage(MY_ORDERS, "Оплата, отмена и состав ваших заказов", myOrdersPage);
        addPage(PREORDER, "Предзаказ товара (компоненты Java Swing)", preorderPanel);
        tables.put(CATALOG, catalogPage.getTable());
        tables.put(CART, cartPage.getTable());
        tables.put(MY_ORDERS, myOrdersPage.getTable());
    }

    private void buildAdminPages() {
        productController = new ProductController(context.getStoreService());
        orderController = new OrderAdminController(context.getOrderService());
        userController = new UserController(context.getAuthService(), user);

        JButton restock = AppStyle.button("Пополнить", "Пополнить склад выбранного товара");
        restock.addActionListener(e -> productController.restock());
        addTablePage(PRODUCTS, "Каталог: футболки, джинсы, куртки и худи", productController,
                "Поиск по названию или типу…", new int[]{1, 2}, table -> {
                    setWidth(table, 0, 56);
                    table.getColumnModel().getColumn(0).setCellRenderer(Renderers.centerRenderer());
                    table.getColumnModel().getColumn(3).setCellRenderer(Renderers.centerRenderer());
                    table.getColumnModel().getColumn(5).setCellRenderer(Renderers.moneyRenderer());
                    table.getColumnModel().getColumn(6).setCellRenderer(Renderers.stockRenderer(StatsService.LOW_STOCK_THRESHOLD));
                    setWidth(table, 6, 90);
                }, productController::refresh, restock);

        JButton details = AppStyle.button("Состав", "Товары в выбранном заказе");
        JButton cancel = AppStyle.dangerButton("Отменить", "Отменить заказ, товары вернутся на склад");
        details.addActionListener(e -> orderController.showDetails());
        cancel.addActionListener(e -> orderController.cancelSelected());
        addTablePage(ORDERS, "Все заказы магазина", orderController,
                "Поиск по покупателю или статусу…", new int[]{1, 3}, table -> {
                    setWidth(table, 0, 60);
                    table.getColumnModel().getColumn(0).setCellRenderer(Renderers.centerRenderer());
                    table.getColumnModel().getColumn(2).setCellRenderer(Renderers.dateRenderer());
                    table.getColumnModel().getColumn(3).setCellRenderer(Renderers.statusRenderer());
                    table.getColumnModel().getColumn(5).setCellRenderer(Renderers.moneyRenderer());
                }, orderController::load, details, cancel);

        addTablePage(USERS, "Покупатели и администраторы", userController,
                "Поиск по логину или имени…", new int[]{1, 2}, table -> {
                    setWidth(table, 0, 56);
                    table.getColumnModel().getColumn(0).setCellRenderer(Renderers.centerRenderer());
                    table.getColumnModel().getColumn(3).setCellRenderer(Renderers.statusRenderer());
                    table.getColumnModel().getColumn(4).setCellRenderer(Renderers.centerRenderer());
                }, userController::load);

        stockPage = new StockPage(context.getLowStockMonitor(), productController);
        addPage(STOCK, "Фоновый поток проверяет остатки на складе", stockPage);
        tables.put(STOCK, stockPage.getTable());
    }

    private void addPage(String name, String subtitle, JComponent page) {
        subtitles.put(name, subtitle);
        content.add(page, name);
    }

    /** Страница-таблица администратора: кнопки вызывают методы контроллера. */
    private void addTablePage(String name, String subtitle, Controller<?> controller, String searchHint,
                              int[] searchColumns, Consumer<JTable> setup, Runnable refreshAction, JButton... extras) {
        DefaultTableModel model = controller.getModel();
        JTable table = new JTable(model);
        AppStyle.styleTable(table);
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);
        setup.accept(table);
        controller.attach(table, this::refreshStats);
        adminControllers.add(controller);
        tables.put(name, table);

        JLabel count = AppStyle.hint(" ");
        Runnable updateCount = () -> count.setText(table.getRowCount() == model.getRowCount()
                ? "Записей: " + model.getRowCount() : "Найдено: " + table.getRowCount() + " из " + model.getRowCount());
        model.addTableModelListener(e -> updateCount.run());

        JTextField search = AppStyle.searchField(searchHint);
        search.getDocument().addDocumentListener(new DocumentListener() {
            private void filter() {
                String text = search.getText().trim();
                sorter.setRowFilter(text.isEmpty() ? null : RowFilter.regexFilter("(?iu)" + Pattern.quote(text), searchColumns));
                updateCount.run();
            }

            @Override
            public void insertUpdate(DocumentEvent e) {
                filter();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                filter();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                filter();
            }
        });

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        for (JButton extra : extras) {
            buttons.add(extra);
        }
        if (controller.canAdd()) {
            JButton add = AppStyle.primaryButton("Add", "Добавить новую запись");
            add.addActionListener(e -> controller.add());
            buttons.add(add);
        }
        if (controller.canEdit()) {
            JButton edit = AppStyle.button("Edit", "Изменить выбранную запись (или двойной клик)");
            edit.addActionListener(e -> controller.edit());
            buttons.add(edit);
            table.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                        controller.edit();
                    }
                }
            });
        }
        if (controller.canDelete()) {
            JButton delete = AppStyle.dangerButton("Delete", "Удалить выбранную запись");
            delete.addActionListener(e -> controller.delete());
            buttons.add(delete);
        }
        JButton refresh = AppStyle.button("Refresh", "Заново загрузить данные из базы");
        refresh.addActionListener(e -> refreshAction.run());
        buttons.add(refresh);

        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setOpaque(false);
        JPanel searchBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        searchBox.setOpaque(false);
        searchBox.add(search);
        toolbar.add(searchBox, BorderLayout.WEST);
        toolbar.add(buttons, BorderLayout.EAST);

        JScrollPane scroll = new JScrollPane(table);
        AppStyle.styleScrollPane(scroll, 12);
        JPanel page = new JPanel(new BorderLayout(0, 12));
        page.setOpaque(false);
        page.add(toolbar, BorderLayout.NORTH);
        page.add(scroll, BorderLayout.CENTER);
        page.add(count, BorderLayout.SOUTH);
        addPage(name, subtitle, page);
    }

    private static void setWidth(JTable table, int column, int width) {
        table.getColumnModel().getColumn(column).setPreferredWidth(width);
        table.getColumnModel().getColumn(column).setMaxWidth(width * 2);
    }

    // ===================== Меню и шапка =====================

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(AppStyle.SIDEBAR);
        sidebar.setBorder(new EmptyBorder(24, 16, 18, 16));
        sidebar.setPreferredSize(new Dimension(224, 0));

        JLabel logo = AppStyle.label("WARDROP", AppStyle.font(Font.BOLD, 24f), Color.WHITE);
        JLabel tagline = AppStyle.label("online clothing store", AppStyle.smallFont(), AppStyle.SIDEBAR_TEXT);
        JPanel stripe = new JPanel();
        stripe.setBackground(AppStyle.YELLOW);
        stripe.setMaximumSize(new Dimension(36, 4));
        JLabel section = AppStyle.label(customer != null ? "МАГАЗИН" : "УПРАВЛЕНИЕ", AppStyle.captionFont(),
                AppStyle.SIDEBAR_CAPTION);
        for (JComponent c : new JComponent[]{logo, tagline, stripe, section}) {
            c.setAlignmentX(Component.LEFT_ALIGNMENT);
        }
        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(tagline);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(stripe);
        sidebar.add(Box.createVerticalStrut(26));
        sidebar.add(section);
        sidebar.add(Box.createVerticalStrut(8));

        for (String name : subtitles.keySet()) {
            if (name.equals(ABOUT)) {
                sidebar.add(Box.createVerticalGlue());
            }
            JToggleButton button = AppStyle.sidebarButton(name);
            button.setActionCommand(name);
            button.setAlignmentX(Component.LEFT_ALIGNMENT);
            button.addActionListener(e -> showPage(name));
            navGroup.add(button);
            navButtons.put(name, button);
            sidebar.add(button);
            sidebar.add(Box.createVerticalStrut(4));
        }

        JPanel userBox = new JPanel(new BorderLayout(0, 10));
        userBox.setOpaque(false);
        userBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        userBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 92));
        JLabel name = AppStyle.label(user.getFullName(), AppStyle.boldFont(), Color.WHITE);
        JLabel role = AppStyle.label(user.getRoleTitle() + " · " + user.getUsername(), AppStyle.smallFont(),
                AppStyle.SIDEBAR_CAPTION);
        JButton logout = AppStyle.button("Выйти", "Выйти из аккаунта");
        logout.addActionListener(e -> logout());
        JPanel names = new JPanel(new GridLayout(2, 1, 0, 2));
        names.setOpaque(false);
        names.add(name);
        names.add(role);
        userBox.add(names, BorderLayout.CENTER);
        userBox.add(logout, BorderLayout.SOUTH);
        sidebar.add(Box.createVerticalStrut(12));
        sidebar.add(userBox);
        return sidebar;
    }

    private JPanel createMain() {
        JPanel main = new JPanel(new BorderLayout(0, 18));
        main.setBackground(AppStyle.BACKGROUND);
        main.setBorder(new EmptyBorder(22, 28, 18, 28));

        JPanel titles = new JPanel(new GridLayout(2, 1, 0, 2));
        titles.setOpaque(false);
        titles.add(pageTitle);
        titles.add(pageSubtitle);

        JProgressBar loading = new JProgressBar();
        loading.setIndeterminate(true);
        loading.setPreferredSize(new Dimension(120, 6));
        loadingBox.setOpaque(false);
        loadingBox.add(AppStyle.hint("Загрузка данных в фоновом потоке…"));
        loadingBox.add(loading);

        lowStockBanner.setOpaque(true);
        lowStockBanner.setBackground(new Color(0xFFF4CC));
        lowStockBanner.setForeground(new Color(0x6B4E00));
        lowStockBanner.setFont(AppStyle.boldFont());
        lowStockBanner.setBorder(new EmptyBorder(8, 12, 8, 12));
        lowStockBanner.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        lowStockBanner.setVisible(false);
        lowStockBanner.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                showPage(STOCK);
            }
        });

        JPanel right = new JPanel();
        right.setOpaque(false);
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
        loadingBox.setAlignmentX(Component.RIGHT_ALIGNMENT);
        lowStockBanner.setAlignmentX(Component.RIGHT_ALIGNMENT);
        right.add(loadingBox);
        right.add(lowStockBanner);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(titles, BorderLayout.WEST);
        top.add(right, BorderLayout.EAST);

        JPanel stats = new JPanel(new GridLayout(1, 4, 14, 0));
        stats.setOpaque(false);
        for (StatCard card : statCards) {
            stats.add(card);
        }
        JPanel header = new JPanel(new BorderLayout(0, 16));
        header.setOpaque(false);
        header.add(top, BorderLayout.NORTH);
        header.add(stats, BorderLayout.CENTER);

        main.add(header, BorderLayout.NORTH);
        main.add(content, BorderLayout.CENTER);
        return main;
    }

    public void showPage(String name) {
        cards.show(content, name);
        pageTitle.setText(name);
        pageSubtitle.setText(subtitles.get(name));
        Enumeration<AbstractButton> buttons = navGroup.getElements();
        while (buttons.hasMoreElements()) {
            AbstractButton b = buttons.nextElement();
            b.setSelected(b.getActionCommand().equals(name));
        }
        if (PREORDER.equals(name)) {
            preorderPanel.reloadProducts();
        }
    }

    // ===================== Запуск, потоки и Observer =====================

    /** Подписка на события и запуск фоновой загрузки данных в отдельном потоке. */
    public void start() {
        context.getEvents().subscribe(this);
        if (customer != null) {
            customer.getCart().addListener(this);
        }
        loadingBox.setVisible(true);
        DataLoaderTask.start(new DataLoaderTask(context.getStoreService(), context.getOrderService(), customer,
                context.getEvents()));
    }

    @Override
    public void onStoreEvent(StoreEvent event) {
        // События могут прийти из фонового потока — обновляем Swing только в EDT
        SwingUtilities.invokeLater(() -> handle(event));
    }

    private void handle(StoreEvent event) {
        StoreEventType type = event.getType();
        if (type == StoreEventType.DATA_LOADED) {
            loadingBox.setVisible(false);
            if (event.getData() instanceof StoreException) {
                StoreException e = (StoreException) event.getData();
                JOptionPane.showMessageDialog(this, e.getMessage(), "Нет подключения к базе данных", JOptionPane.ERROR_MESSAGE);
                return;
            }
            refreshAll();
            if (customer == null) {
                context.getLowStockMonitor().start();
            }
        } else if (type == StoreEventType.LOW_STOCK && customer == null) {
            showLowStock((LowStockReport) event.getData());
        } else if (type == StoreEventType.PRODUCTS_CHANGED || type == StoreEventType.ORDERS_CHANGED
                || type == StoreEventType.USERS_CHANGED) {
            refreshAll();
        }
    }

    @Override
    public void onCartChanged(Cart cart) {
        SwingUtilities.invokeLater(() -> {
            cartPage.refresh();
            updateCartBadge();
            refreshStats();
        });
    }

    private void refreshAll() {
        if (customer != null) {
            catalogPage.refresh();
            cartPage.refresh();
            myOrdersPage.refresh();
            updateCartBadge();
        } else {
            for (Controller<?> controller : adminControllers) {
                controller.load();
            }
            if (context.getLowStockMonitor().isRunning()) {
                new Thread(context.getLowStockMonitor()::checkNow, "Проверка остатков").start();
            }
        }
        refreshStats();
    }

    private void updateCartBadge() {
        int count = customer.getCart().getItemCount();
        navButtons.get(CART).setText(count == 0 ? CART : CART + "  (" + count + ")");
    }

    private void showLowStock(LowStockReport report) {
        stockPage.update(report);
        int count = report.getLowStock().size();
        lowStockBanner.setVisible(count > 0);
        lowStockBanner.setText("⚠ Мало на складе: " + count + " товар(а) — открыть «Склад»");
        navButtons.get(STOCK).setText(count == 0 ? STOCK : STOCK + "  (" + count + ")");
    }

    private void refreshStats() {
        if (customer != null) {
            Cart cart = customer.getCart();
            int paid = 0;
            double spent = 0;
            for (Order order : customer.getOrders()) {
                if (order.getStatus() == OrderStatus.PAID) {
                    paid++;
                    spent += order.getTotal();
                }
            }
            statCards[0].setTitle("В корзине");
            statCards[0].setValue(cart.getItemCount() + " шт.", Renderers.money(cart.getTotal()));
            statCards[1].setTitle("Ваша скидка");
            statCards[1].setValue(Math.round(customer.getDiscountRate() * 100) + "%", "для зарегистрированных");
            statCards[2].setTitle("Мои заказы");
            statCards[2].setValue(String.valueOf(customer.getOrders().size()), "оплачено: " + paid);
            statCards[3].setTitle("Оплачено");
            statCards[3].setValue(Renderers.money(spent), "по всем заказам");
            return;
        }
        try {
            StatsDto s = context.getStatsService().load();
            statCards[0].setTitle("Товаров");
            statCards[0].setValue(String.valueOf(s.getProducts()), s.getUnitsInStock() + " ед. · мало: " + s.getLowStock());
            statCards[1].setTitle("Стоимость склада");
            statCards[1].setValue(Renderers.money(s.getStockValue()), "по текущим ценам");
            statCards[2].setTitle("Покупателей");
            statCards[2].setValue(String.valueOf(s.getCustomers()), "зарегистрировано");
            statCards[3].setTitle("Заказов");
            statCards[3].setValue(String.valueOf(s.getOrders()), "выручка " + Renderers.money(s.getRevenue()));
        } catch (StoreException e) {
            statCards[0].setValue("—", "нет данных");
        }
    }

    private void logout() {
        context.getEvents().unsubscribe(this);
        if (customer != null) {
            customer.getCart().removeListener(this);
        } else {
            context.getLowStockMonitor().stop();
        }
        dispose();
        new LoginFrame(context).setVisible(true);
    }

    public JTable getTable(String page) {
        return tables.get(page);
    }

    public ComponentsPanel getPreorderPanel() {
        return preorderPanel;
    }
}
