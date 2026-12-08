package kz.wardrop.domain.repository;

import kz.wardrop.domain.entity.Product;
import kz.wardrop.domain.exception.DataAccessException;

import java.util.List;

/** Интерфейс хранилища товаров. Реализация — в слое infrastructure (JDBC). */
public interface ProductRepository {

    List<Product> findAll() throws DataAccessException;

    Product findById(int id) throws DataAccessException;

    int add(Product product) throws DataAccessException;

    boolean update(Product product) throws DataAccessException;

    boolean delete(int id) throws DataAccessException;

    boolean increaseStock(int id, int quantity) throws DataAccessException;

    List<Product> findLowStock(int threshold) throws DataAccessException;
}
