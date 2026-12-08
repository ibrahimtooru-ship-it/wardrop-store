package kz.wardrop.domain.repository;

import kz.wardrop.domain.entity.User;
import kz.wardrop.domain.exception.DataAccessException;

import java.util.List;

/** Интерфейс хранилища пользователей. */
public interface UserRepository {

    List<User> findAll() throws DataAccessException;

    User findByUsername(String username) throws DataAccessException;

    int add(User user) throws DataAccessException;

    boolean delete(int id) throws DataAccessException;
}
