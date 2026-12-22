package kz.wardrop.fake;

import kz.wardrop.domain.entity.User;
import kz.wardrop.domain.repository.UserRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Хранилище пользователей в памяти (Map: логин → пользователь). */
public class InMemoryUserRepository implements UserRepository {
    private final Map<String, User> byUsername = new HashMap<>();
    private int nextId = 1;

    @Override
    public List<User> findAll() {
        return new ArrayList<>(byUsername.values());
    }

    @Override
    public User findByUsername(String username) {
        return byUsername.get(username);
    }

    @Override
    public int add(User user) {
        user.setId(nextId++);
        byUsername.put(user.getUsername(), user);
        return user.getId();
    }

    @Override
    public boolean delete(int id) {
        return byUsername.values().removeIf(u -> u.getId() == id);
    }
}
