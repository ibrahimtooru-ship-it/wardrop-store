package kz.wardrop.domain.entity;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Данные доставки заказа (из первого проекта). Композиция: часть Order. */
public class OrderDetails {
    private final String deliveryAddress;
    private final String phone;
    private final LocalDateTime createdAt;

    public OrderDetails(String deliveryAddress, String phone) {
        this(deliveryAddress, phone, LocalDateTime.now());
    }

    public OrderDetails(String deliveryAddress, String phone, LocalDateTime createdAt) {
        this.deliveryAddress = deliveryAddress;
        this.phone = phone;
        this.createdAt = createdAt;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public String getPhone() {
        return phone;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    @Override
    public String toString() {
        return "создан " + createdAt.format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"))
                + " | доставка: " + deliveryAddress + " | тел.: " + phone;
    }
}
