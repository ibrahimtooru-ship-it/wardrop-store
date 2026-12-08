package kz.wardrop.presentation.ui;

import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;

/** О программе: как устроен проект и из каких работ он вырос. */
public class AboutPanel extends JPanel {

    public AboutPanel() {
        setLayout(new BorderLayout());
        setOpaque(false);

        JPanel card = AppStyle.card(22);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        JLabel text = new JLabel("<html><body style='width:640px; font-size:12px'>"
                + "<h2 style='margin:0 0 6px 0'>Wardrop — Online Clothing Store</h2>"
                + "<p>Финальная версия проекта «Online Clothing Store»: консольный магазин из первого проекта "
                + "получил базу данных MySQL, графический интерфейс и чистую архитектуру.</p><br>"
                + "<p><b>Слои</b></p><ul>"
                + "<li><b>domain</b> — сущности первого проекта (User, Product, Cart, Order, Payment…) и интерфейсы репозиториев;</li>"
                + "<li><b>application</b> — сервисы AuthService, StoreService, OrderService, паттерны и фоновые задачи;</li>"
                + "<li><b>infrastructure</b> — JDBC-репозитории, DatabaseConfig (db.properties), хэширование паролей;</li>"
                + "<li><b>presentation</b> — контроллеры и окна Swing.</li></ul><br>"
                + "<p><b>Что применено</b>: коллекции (List, Map, Set, LinkedList, Iterator), потоки "
                + "(загрузка данных, монитор остатков), паттерны Builder, Observer, Strategy, Singleton, "
                + "принципы SOLID, CRUD в MySQL, Swing + FlatLaf.</p><br>"
                + "<p style='color:#666C7A'>Авторы: Багдаулетов Ибрахим, Садыков Шахмурат · группа 24.250</p>"
                + "</body></html>");
        text.setFont(AppStyle.bodyFont());
        card.add(text);
        JScrollPane scroll = new JScrollPane(card);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        add(scroll, BorderLayout.NORTH);
    }
}
