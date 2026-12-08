package kz.wardrop.domain.entity;

import kz.wardrop.domain.exception.StoreException;

import java.time.LocalDateTime;

/**
 * Оплата заказа (из первого проекта).
 * Новое: полный номер карты не сохраняется — только последние 4 цифры.
 */
public class Payment {
    private final double amount;
    private final PaymentMethod method;
    private final String cardNumber;
    private String cardLast4;
    private boolean paid;
    private LocalDateTime paidAt;

    public Payment(double amount, PaymentMethod method, String cardNumber) {
        this.amount = amount;
        this.method = method;
        this.cardNumber = cardNumber;
        this.paid = false;
    }

    /** Для оплаты, загруженной из базы. */
    public Payment(double amount, PaymentMethod method, String cardLast4, LocalDateTime paidAt) {
        this(amount, method, null);
        this.cardLast4 = cardLast4;
        this.paid = true;
        this.paidAt = paidAt;
    }

    public double getAmount() {
        return amount;
    }

    public PaymentMethod getMethod() {
        return method;
    }

    public boolean isPaid() {
        return paid;
    }

    public String getCardLast4() {
        return cardLast4;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }

    public void process() throws StoreException {
        if (amount <= 0) {
            throw new StoreException("Сумма оплаты должна быть больше 0.");
        }
        if (method == PaymentMethod.CARD) {
            String digits = cardNumber == null ? "" : cardNumber.replace(" ", "");
            if (!digits.matches("\\d{16}")) {
                throw new StoreException("Неверный номер карты: нужно 16 цифр.");
            }
            cardLast4 = digits.substring(12);
        }
        paid = true;
        paidAt = LocalDateTime.now();
    }

    @Override
    public String toString() {
        String card = cardLast4 == null ? "" : " •••• " + cardLast4;
        return method.getTitle() + card + (paid ? " (оплачено)" : " (не оплачено)");
    }
}
