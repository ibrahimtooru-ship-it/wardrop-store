package kz.wardrop.infrastructure.datasource;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Настройки подключения к базе (паттерн Singleton: один объект на всё приложение).
 * Логин и пароль читаются из файла db.properties, которого нет в GitHub (.gitignore).
 * Развитие класса DBConnection из CRUD-работы.
 */
public final class DatabaseConfig {
    private static final String FILE = "db.properties";
    private static DatabaseConfig instance;

    private final String url;
    private final String user;
    private final String password;
    private final String problem;

    private DatabaseConfig() {
        Properties props = new Properties();
        String error = null;
        try (InputStream in = open()) {
            if (in == null) {
                error = "Не найден файл db.properties. Скопируйте db.properties.example в "
                        + "src/main/resources/db.properties и впишите свой пароль MySQL.";
            } else {
                props.load(new InputStreamReader(in, StandardCharsets.UTF_8));
            }
        } catch (IOException e) {
            error = "Не удалось прочитать db.properties: " + e.getMessage();
        }
        this.url = props.getProperty("db.url",
                "jdbc:mysql://localhost:3306/wardrop_store?useUnicode=true&characterEncoding=UTF-8");
        this.user = props.getProperty("db.user", "root");
        this.password = props.getProperty("db.password", "");
        this.problem = error;
    }

    /** Сначала файл рядом с программой, затем ресурс из src/main/resources. */
    private static InputStream open() throws IOException {
        Path local = Paths.get(FILE);
        if (Files.exists(local)) {
            return new FileInputStream(local.toFile());
        }
        return DatabaseConfig.class.getClassLoader().getResourceAsStream(FILE);
    }

    public static synchronized DatabaseConfig getInstance() {
        if (instance == null) {
            instance = new DatabaseConfig();
        }
        return instance;
    }

    public Connection getConnection() throws SQLException {
        if (problem != null) {
            throw new SQLException(problem, "CONFIG", -1);
        }
        return DriverManager.getConnection(url, user, password);
    }
}
