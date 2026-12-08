package kz.wardrop.infrastructure.repository;

import kz.wardrop.domain.entity.CartItem;
import kz.wardrop.domain.entity.Customer;
import kz.wardrop.domain.entity.Order;
import kz.wardrop.domain.entity.OrderDetails;
import kz.wardrop.domain.entity.OrderStatus;
import kz.wardrop.domain.entity.Payment;
import kz.wardrop.domain.entity.PaymentMethod;
import kz.wardrop.domain.exception.DataAccessException;
import kz.wardrop.domain.exception.OutOfStockException;
import kz.wardrop.domain.repository.OrderRepository;
import kz.wardrop.infrastructure.datasource.DatabaseConfig;
import kz.wardrop.infrastructure.datasource.SqlErrorHandler;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** JDBC-реализация OrderRepository. Изменяющие операции выполняются в транзакциях. */
public class OrderRepositoryImpl implements OrderRepository {
    private static final String SELECT_ORDERS =
            "SELECT o.order_id, o.created_at, o.address, o.phone, o.status, o.discount_rate, "
                    + "u.user_id, u.username, u.full_name, "
                    + "p.amount, p.method, p.card_last4, p.paid_at "
                    + "FROM orders o JOIN users u ON o.customer_id = u.user_id "
                    + "LEFT JOIN payments p ON p.order_id = o.order_id ";
    private static final String SELECT_ITEMS =
            "SELECT oi.order_id, oi.quantity, oi.price AS item_price, pr.product_id, pr.type, pr.name, pr.size, "
                    + "pr.price, pr.stock, pr.long_sleeve, pr.fit, pr.waterproof, pr.has_hood "
                    + "FROM order_items oi JOIN products pr ON oi.product_id = pr.product_id ";

    private final DatabaseConfig db;

    public OrderRepositoryImpl(DatabaseConfig db) {
        this.db = db;
    }

    @Override
    public List<Order> findAll() throws DataAccessException {
        return load(null, null);
    }

    @Override
    public List<Order> findByCustomer(Customer customer) throws DataAccessException {
        return load(customer.getId(), customer);
    }

    private List<Order> load(Integer customerId, Customer knownCustomer) throws DataAccessException {
        String where = customerId == null ? "" : "WHERE o.customer_id = ? ";
        String itemsWhere = customerId == null ? ""
                : "WHERE oi.order_id IN (SELECT order_id FROM orders WHERE customer_id = ?) ";
        try (Connection conn = db.getConnection()) {
            // 1) позиции всех нужных заказов, сгруппированные по номеру заказа (Map)
            Map<Integer, List<CartItem>> itemsByOrder = new HashMap<>();
            try (PreparedStatement ps = conn.prepareStatement(SELECT_ITEMS + itemsWhere)) {
                if (customerId != null) {
                    ps.setInt(1, customerId);
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        CartItem item = new CartItem(ProductRepositoryImpl.map(rs),
                                rs.getInt("quantity"), rs.getDouble("item_price"));
                        itemsByOrder.computeIfAbsent(rs.getInt("order_id"), k -> new ArrayList<>()).add(item);
                    }
                }
            }
            // 2) сами заказы
            List<Order> orders = new ArrayList<>();
            try (PreparedStatement ps = conn.prepareStatement(SELECT_ORDERS + where + "ORDER BY o.order_id DESC")) {
                if (customerId != null) {
                    ps.setInt(1, customerId);
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        int id = rs.getInt("order_id");
                        Customer customer = knownCustomer != null ? knownCustomer
                                : new Customer(rs.getInt("user_id"), rs.getString("username"), "", "", rs.getString("full_name"));
                        OrderDetails details = new OrderDetails(rs.getString("address"), rs.getString("phone"),
                                rs.getTimestamp("created_at").toLocalDateTime());
                        Payment payment = null;
                        if (rs.getString("method") != null) {
                            Timestamp paidAt = rs.getTimestamp("paid_at");
                            payment = new Payment(rs.getDouble("amount"), PaymentMethod.valueOf(rs.getString("method")),
                                    rs.getString("card_last4"), paidAt == null ? null : paidAt.toLocalDateTime());
                        }
                        orders.add(new Order(id, customer, itemsByOrder.getOrDefault(id, new ArrayList<>()), details,
                                OrderStatus.valueOf(rs.getString("status")), payment, rs.getDouble("discount_rate")));
                    }
                }
            }
            return orders;
        } catch (SQLException e) {
            throw SqlErrorHandler.wrap(e);
        }
    }

    @Override
    public int create(Order order) throws DataAccessException, OutOfStockException {
        String lockSql = "SELECT name, stock FROM products WHERE product_id = ? FOR UPDATE";
        String orderSql = "INSERT INTO orders (customer_id, address, phone, status, discount_rate) VALUES (?, ?, ?, ?, ?)";
        String itemSql = "INSERT INTO order_items (order_id, product_id, quantity, price) VALUES (?, ?, ?, ?)";
        String stockSql = "UPDATE products SET stock = stock - ? WHERE product_id = ?";
        try (Connection conn = db.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement lock = conn.prepareStatement(lockSql);
                 PreparedStatement insertOrder = conn.prepareStatement(orderSql, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement insertItem = conn.prepareStatement(itemSql);
                 PreparedStatement reduce = conn.prepareStatement(stockSql)) {

                // проверка остатков с блокировкой строк: никто не купит тот же товар одновременно
                for (CartItem item : order.getItems()) {
                    lock.setInt(1, item.getProduct().getId());
                    try (ResultSet rs = lock.executeQuery()) {
                        if (!rs.next()) {
                            throw new OutOfStockException(item.getProduct().getName(), 0);
                        }
                        if (rs.getInt("stock") < item.getQuantity()) {
                            throw new OutOfStockException(rs.getString("name"), rs.getInt("stock"));
                        }
                    }
                }

                insertOrder.setInt(1, order.getCustomer().getId());
                insertOrder.setString(2, order.getDetails().getDeliveryAddress());
                insertOrder.setString(3, order.getDetails().getPhone());
                insertOrder.setString(4, order.getStatus().name());
                insertOrder.setDouble(5, order.getDiscountRate());
                insertOrder.executeUpdate();
                int orderId;
                try (ResultSet keys = insertOrder.getGeneratedKeys()) {
                    keys.next();
                    orderId = keys.getInt(1);
                }

                for (CartItem item : order.getItems()) {
                    insertItem.setInt(1, orderId);
                    insertItem.setInt(2, item.getProduct().getId());
                    insertItem.setInt(3, item.getQuantity());
                    insertItem.setDouble(4, item.getPrice());
                    insertItem.executeUpdate();

                    reduce.setInt(1, item.getQuantity());
                    reduce.setInt(2, item.getProduct().getId());
                    reduce.executeUpdate();
                }
                conn.commit();
                order.setId(orderId);
                return orderId;
            } catch (SQLException | OutOfStockException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw SqlErrorHandler.wrap(e);
        }
    }

    @Override
    public void savePayment(Order order, Payment payment) throws DataAccessException {
        String paymentSql = "INSERT INTO payments (order_id, amount, method, card_last4) VALUES (?, ?, ?, ?)";
        String statusSql = "UPDATE orders SET status = 'PAID' WHERE order_id = ? AND status = 'NEW'";
        try (Connection conn = db.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement status = conn.prepareStatement(statusSql);
                 PreparedStatement insert = conn.prepareStatement(paymentSql)) {
                status.setInt(1, order.getId());
                if (status.executeUpdate() == 0) {
                    conn.rollback();
                    throw new DataAccessException("Заказ №" + order.getId() + " уже оплачен или отменён.", null);
                }
                insert.setInt(1, order.getId());
                insert.setDouble(2, payment.getAmount());
                insert.setString(3, payment.getMethod().name());
                insert.setString(4, payment.getCardLast4());
                insert.executeUpdate();
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw SqlErrorHandler.wrap(e);
        }
    }

    @Override
    public void cancel(Order order) throws DataAccessException {
        String statusSql = "UPDATE orders SET status = 'CANCELLED' WHERE order_id = ? AND status <> 'CANCELLED'";
        String returnSql = "UPDATE products p JOIN order_items oi ON p.product_id = oi.product_id "
                + "SET p.stock = p.stock + oi.quantity WHERE oi.order_id = ?";
        try (Connection conn = db.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement status = conn.prepareStatement(statusSql);
                 PreparedStatement returnStock = conn.prepareStatement(returnSql)) {
                status.setInt(1, order.getId());
                if (status.executeUpdate() == 0) {
                    conn.rollback();
                    throw new DataAccessException("Заказ №" + order.getId() + " уже отменён.", null);
                }
                // товары возвращаются на склад (как Order.cancel() в первом проекте)
                returnStock.setInt(1, order.getId());
                returnStock.executeUpdate();
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw SqlErrorHandler.wrap(e);
        }
    }
}
