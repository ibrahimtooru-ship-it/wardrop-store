package kz.wardrop.infrastructure.repository;

import kz.wardrop.domain.entity.Admin;
import kz.wardrop.domain.entity.Customer;
import kz.wardrop.domain.entity.User;
import kz.wardrop.domain.exception.DataAccessException;
import kz.wardrop.domain.repository.UserRepository;
import kz.wardrop.infrastructure.datasource.DatabaseConfig;
import kz.wardrop.infrastructure.datasource.SqlErrorHandler;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** JDBC-реализация UserRepository. */
public class UserRepositoryImpl implements UserRepository {
    private static final String SELECT = "SELECT user_id, username, password_hash, salt, full_name, role FROM users ";

    private final DatabaseConfig db;

    public UserRepositoryImpl(DatabaseConfig db) {
        this.db = db;
    }

    @Override
    public List<User> findAll() throws DataAccessException {
        List<User> users = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT + "ORDER BY role, user_id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                users.add(map(rs));
            }
        } catch (SQLException e) {
            throw SqlErrorHandler.wrap(e);
        }
        return users;
    }

    @Override
    public User findByUsername(String username) throws DataAccessException {
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT + "WHERE username = ?")) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw SqlErrorHandler.wrap(e);
        }
    }

    @Override
    public int add(User user) throws DataAccessException {
        String sql = "INSERT INTO users (username, password_hash, salt, full_name, role) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPasswordHash());
            ps.setString(3, user.getSalt());
            ps.setString(4, user.getFullName());
            ps.setString(5, user.getRole());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                int id = keys.next() ? keys.getInt(1) : 0;
                user.setId(id);
                return id;
            }
        } catch (SQLException e) {
            throw SqlErrorHandler.wrap(e);
        }
    }

    @Override
    public boolean delete(int id) throws DataAccessException {
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM users WHERE user_id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw SqlErrorHandler.wrap(e);
        }
    }

    private User map(ResultSet rs) throws SQLException {
        int id = rs.getInt("user_id");
        String username = rs.getString("username");
        String hash = rs.getString("password_hash");
        String salt = rs.getString("salt");
        String name = rs.getString("full_name");
        // Полиморфизм: по роли создаётся нужный наследник User
        if ("ADMIN".equals(rs.getString("role"))) {
            return new Admin(id, username, hash, salt, name);
        }
        return new Customer(id, username, hash, salt, name);
    }
}
