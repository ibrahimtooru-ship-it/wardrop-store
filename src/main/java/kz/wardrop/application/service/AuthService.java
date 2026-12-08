package kz.wardrop.application.service;

import kz.wardrop.application.event.EventBus;
import kz.wardrop.application.event.StoreEventType;
import kz.wardrop.application.security.PasswordEncoder;
import kz.wardrop.domain.entity.Customer;
import kz.wardrop.domain.entity.User;
import kz.wardrop.domain.exception.StoreException;
import kz.wardrop.domain.repository.UserRepository;

import java.util.List;

/**
 * Регистрация и вход (из первого проекта).
 * Изменение: пользователи хранятся в базе, пароли — в виде хэша с солью.
 */
public class AuthService {
    private final UserRepository repository;
    private final PasswordEncoder encoder;
    private final EventBus events;

    public AuthService(UserRepository repository, PasswordEncoder encoder, EventBus events) {
        this.repository = repository;
        this.encoder = encoder;
        this.events = events;
    }

    public Customer register(String username, String password, String fullName) throws StoreException {
        if (username == null || username.trim().isEmpty()) {
            throw new StoreException("Логин не может быть пустым.");
        }
        if (!username.trim().matches("[A-Za-z0-9_.]{3,50}")) {
            throw new StoreException("Логин: от 3 до 50 латинских букв, цифр, точек или _.");
        }
        if (password == null || password.length() < 4) {
            throw new StoreException("Пароль должен содержать не менее 4 символов.");
        }
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new StoreException("Имя не может быть пустым.");
        }
        if (repository.findByUsername(username.trim()) != null) {
            throw new StoreException("Пользователь «" + username.trim() + "» уже существует.");
        }
        String salt = encoder.generateSalt();
        Customer customer = new Customer(0, username.trim(), encoder.hash(password, salt), salt, fullName.trim());
        repository.add(customer);
        events.publish(StoreEventType.USERS_CHANGED);
        return customer;
    }

    public User login(String username, String password) throws StoreException {
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            throw new StoreException("Введите логин и пароль.");
        }
        User user = repository.findByUsername(username.trim());
        if (user == null) {
            throw new StoreException("Пользователь не найден.");
        }
        if (!encoder.matches(password, user.getSalt(), user.getPasswordHash())) {
            throw new StoreException("Неверный пароль.");
        }
        return user;
    }

    public List<User> getAllUsers() throws StoreException {
        return repository.findAll();
    }

    public void deleteUser(int id, User currentUser) throws StoreException {
        if (currentUser != null && currentUser.getId() == id) {
            throw new StoreException("Нельзя удалить свою учётную запись.");
        }
        if (!repository.delete(id)) {
            throw new StoreException("Пользователь не найден. Обновите список.");
        }
        events.publish(StoreEventType.USERS_CHANGED);
    }
}
