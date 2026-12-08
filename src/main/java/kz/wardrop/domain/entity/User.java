package kz.wardrop.domain.entity;

/**
 * Пользователь магазина (из первого проекта).
 * Изменение: id теперь выдаёт база данных (AUTO_INCREMENT) вместо static counter,
 * а пароль хранится как хэш с солью, а не открытым текстом.
 */
public abstract class User {
    private int id;
    private String username;
    private String passwordHash;
    private String salt;
    private String fullName;

    protected User(int id, String username, String passwordHash, String salt, String fullName) {
        this.id = id;
        setUsername(username);
        this.passwordHash = passwordHash;
        this.salt = salt;
        setFullName(fullName);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Логин не может быть пустым.");
        }
        this.username = username.trim();
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Имя не может быть пустым.");
        }
        this.fullName = fullName.trim();
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getSalt() {
        return salt;
    }

    // Абстрактные методы: каждый наследник реализует их по-своему (полиморфизм)
    public abstract String getRole();

    public abstract String getRoleTitle();

    public abstract double getDiscountRate();

    @Override
    public String toString() {
        return fullName + " (" + username + ")";
    }
}
