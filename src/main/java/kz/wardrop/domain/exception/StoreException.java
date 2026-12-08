package kz.wardrop.domain.exception;

/** Ошибка бизнес-логики магазина (из первого проекта). */
public class StoreException extends Exception {
    public StoreException(String message) {
        super(message);
    }

    public StoreException(String message, Throwable cause) {
        super(message, cause);
    }
}
