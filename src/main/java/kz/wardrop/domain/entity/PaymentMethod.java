package kz.wardrop.domain.entity;

/** Способ оплаты (из первого проекта). */
public enum PaymentMethod {
    CARD("Карта"),
    CASH("Наличные");

    private final String title;

    PaymentMethod(String title) {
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
