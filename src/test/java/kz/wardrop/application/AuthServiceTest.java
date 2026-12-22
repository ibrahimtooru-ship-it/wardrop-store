package kz.wardrop.application;

import kz.wardrop.application.event.EventBus;
import kz.wardrop.application.service.AuthService;
import kz.wardrop.domain.entity.Customer;
import kz.wardrop.domain.entity.User;
import kz.wardrop.domain.exception.StoreException;
import kz.wardrop.fake.InMemoryUserRepository;
import kz.wardrop.infrastructure.security.Sha256PasswordEncoder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("AuthService: регистрация и вход")
class AuthServiceTest {
    private AuthService auth;

    @BeforeEach
    void setUp() {
        auth = new AuthService(new InMemoryUserRepository(), new Sha256PasswordEncoder(), new EventBus());
    }

    @Test
    @DisplayName("регистрация и вход; пароль хранится только как хэш")
    void registerAndLogin() throws StoreException {
        Customer customer = auth.register("erlan", "erlan123", "Ерлан Нурланов");
        assertNotEquals("erlan123", customer.getPasswordHash());
        assertEquals(64, customer.getPasswordHash().length());
        User user = auth.login("erlan", "erlan123");
        assertInstanceOf(Customer.class, user);
    }

    @Test
    @DisplayName("ошибки входа и регистрации")
    void errors() throws StoreException {
        auth.register("erlan", "erlan123", "Ерлан");
        assertEquals("Неверный пароль.",
                assertThrows(StoreException.class, () -> auth.login("erlan", "wrong")).getMessage());
        assertEquals("Пользователь не найден.",
                assertThrows(StoreException.class, () -> auth.login("nobody", "1234")).getMessage());
        assertThrows(StoreException.class, () -> auth.register("erlan", "1234", "Дубль"));
        assertThrows(StoreException.class, () -> auth.register("ер лан", "1234", "Кириллица"));
        assertThrows(StoreException.class, () -> auth.register("newuser", "12", "Короткий пароль"));
    }
}
