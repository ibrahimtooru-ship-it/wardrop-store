package kz.wardrop.domain.repository;

import kz.wardrop.domain.entity.Customer;
import kz.wardrop.domain.entity.Order;
import kz.wardrop.domain.entity.Payment;
import kz.wardrop.domain.exception.DataAccessException;
import kz.wardrop.domain.exception.OutOfStockException;

import java.util.List;

/** Интерфейс хранилища заказов. */
public interface OrderRepository {

    List<Order> findAll() throws DataAccessException;

    List<Order> findByCustomer(Customer customer) throws DataAccessException;

    /** Сохраняет заказ и уменьшает остатки в одной транзакции. */
    int create(Order order) throws DataAccessException, OutOfStockException;

    /** Сохраняет оплату и меняет статус на PAID. */
    void savePayment(Order order, Payment payment) throws DataAccessException;

    /** Отменяет заказ и возвращает товары на склад. */
    void cancel(Order order) throws DataAccessException;
}
