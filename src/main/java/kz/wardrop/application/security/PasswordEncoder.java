package kz.wardrop.application.security;

/** Шифрование паролей. Интерфейс в application, реализация — в infrastructure (DIP). */
public interface PasswordEncoder {
    String generateSalt();

    String hash(String password, String salt);

    default boolean matches(String password, String salt, String expectedHash) {
        return hash(password, salt).equals(expectedHash);
    }
}
