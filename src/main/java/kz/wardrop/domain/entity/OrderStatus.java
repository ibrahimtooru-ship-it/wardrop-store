package kz.wardrop.domain.entity;

/** Статус заказа (из первого проекта). */
public enum OrderStatus {
    NEW("Новый"),
    PAID("Оплачен"),
    CANCELLED("Отменён");

    private final String title;

    OrderStatus(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }

    @Override
    public String toString() {
        return title;
    }
}
