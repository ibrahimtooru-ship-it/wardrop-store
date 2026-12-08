package kz.wardrop.infrastructure.repository;

import kz.wardrop.application.builder.ProductBuilder;
import kz.wardrop.domain.entity.Hoodie;
import kz.wardrop.domain.entity.Jacket;
import kz.wardrop.domain.entity.Jeans;
import kz.wardrop.domain.entity.Product;
import kz.wardrop.domain.entity.ProductType;
import kz.wardrop.domain.entity.TShirt;
import kz.wardrop.domain.exception.DataAccessException;
import kz.wardrop.domain.repository.ProductRepository;
import kz.wardrop.infrastructure.datasource.DatabaseConfig;
import kz.wardrop.infrastructure.datasource.SqlErrorHandler;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/** JDBC-реализация ProductRepository. */
public class ProductRepositoryImpl implements ProductRepository {
    private static final String SELECT = "SELECT product_id, type, name, size, price, stock, "
            + "long_sleeve, fit, waterproof, has_hood FROM products ";

    private final DatabaseConfig db;

    public ProductRepositoryImpl(DatabaseConfig db) {
        this.db = db;
    }

    @Override
    public List<Product> findAll() throws DataAccessException {
        return query(SELECT + "ORDER BY product_id", null);
    }

    @Override
    public Product findById(int id) throws DataAccessException {
        List<Product> list = query(SELECT + "WHERE product_id = ?", id);
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public List<Product> findLowStock(int threshold) throws DataAccessException {
        return query(SELECT + "WHERE stock <= ? ORDER BY stock, name", threshold);
    }

    @Override
    public int add(Product product) throws DataAccessException {
        String sql = "INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, product.getType().name());
            fill(ps, product, 2);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                int id = keys.next() ? keys.getInt(1) : 0;
                product.setId(id);
                return id;
            }
        } catch (SQLException e) {
            throw SqlErrorHandler.wrap(e);
        }
    }

    @Override
    public boolean update(Product product) throws DataAccessException {
        String sql = "UPDATE products SET type = ?, name = ?, size = ?, price = ?, stock = ?, "
                + "long_sleeve = ?, fit = ?, waterproof = ?, has_hood = ? WHERE product_id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, product.getType().name());
            fill(ps, product, 2);
            ps.setInt(10, product.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw SqlErrorHandler.wrap(e);
        }
    }

    @Override
    public boolean delete(int id) throws DataAccessException {
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM products WHERE product_id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw SqlErrorHandler.wrap(e);
        }
    }

    @Override
    public boolean increaseStock(int id, int quantity) throws DataAccessException {
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement("UPDATE products SET stock = stock + ? WHERE product_id = ?")) {
            ps.setInt(1, quantity);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw SqlErrorHandler.wrap(e);
        }
    }

    /** Заполняет общие поля и поле, особое для каждого типа товара. */
    private void fill(PreparedStatement ps, Product p, int start) throws SQLException {
        ps.setString(start, p.getName());
        ps.setString(start + 1, p.getSize());
        ps.setDouble(start + 2, p.getPrice());
        ps.setInt(start + 3, p.getStock());
        setBool(ps, start + 4, p instanceof TShirt ? ((TShirt) p).isLongSleeve() : null);
        if (p instanceof Jeans) {
            ps.setString(start + 5, ((Jeans) p).getFit());
        } else {
            ps.setNull(start + 5, Types.VARCHAR);
        }
        setBool(ps, start + 6, p instanceof Jacket ? ((Jacket) p).isWaterproof() : null);
        setBool(ps, start + 7, p instanceof Hoodie ? ((Hoodie) p).hasHood() : null);
    }

    private void setBool(PreparedStatement ps, int index, Boolean value) throws SQLException {
        if (value == null) {
            ps.setNull(index, Types.BOOLEAN);
        } else {
            ps.setBoolean(index, value);
        }
    }

    static Product map(ResultSet rs) throws SQLException {
        // Builder собирает нужный класс-наследник по типу из базы
        return new ProductBuilder()
                .id(rs.getInt("product_id"))
                .type(ProductType.valueOf(rs.getString("type")))
                .name(rs.getString("name"))
                .size(rs.getString("size"))
                .price(rs.getDouble("price"))
                .stock(rs.getInt("stock"))
                .longSleeve(rs.getBoolean("long_sleeve"))
                .fit(rs.getString("fit"))
                .waterproof(rs.getBoolean("waterproof"))
                .hasHood(rs.getBoolean("has_hood"))
                .build();
    }

    private List<Product> query(String sql, Object param) throws DataAccessException {
        List<Product> list = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (param != null) {
                ps.setObject(1, param);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        } catch (SQLException e) {
            throw SqlErrorHandler.wrap(e);
        }
        return list;
    }
}
