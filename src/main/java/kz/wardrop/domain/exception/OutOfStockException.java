package kz.wardrop.domain.exception;

/** Товара не хватает на складе (из первого проекта). */
public class OutOfStockException extends StoreException {
    public OutOfStockException(String productName, int available) {
        super("Недостаточно товара «" + productName + "». В наличии: " + available + " шт.");
    }
}
